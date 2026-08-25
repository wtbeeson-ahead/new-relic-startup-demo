package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.AddOrderItemRequest;
import com.ahead.newrelictest.medium.dto.CreateOrderRequest;
import com.ahead.newrelictest.medium.dto.PriceCalculationResponse;
import com.ahead.newrelictest.medium.dto.SalesOrderResponse;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.Customer;
import com.ahead.newrelictest.medium.entity.Discount;
import com.ahead.newrelictest.medium.entity.OrderItem;
import com.ahead.newrelictest.medium.entity.OrderStatus;
import com.ahead.newrelictest.medium.entity.PriceType;
import com.ahead.newrelictest.medium.entity.SalesOrder;
import com.ahead.newrelictest.medium.entity.Warehouse;
import com.ahead.newrelictest.medium.exception.InvalidOrderStatusException;
import com.ahead.newrelictest.medium.exception.OrderNotFoundException;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.CustomerRepository;
import com.ahead.newrelictest.medium.repository.DiscountRepository;
import com.ahead.newrelictest.medium.repository.OrderItemRepository;
import com.ahead.newrelictest.medium.repository.SalesOrderRepository;
import com.ahead.newrelictest.medium.repository.WarehouseRepository;
import com.ahead.newrelictest.medium.util.OrderNumberGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SalesOrderService {

	private final SalesOrderRepository salesOrderRepository;
	private final OrderItemRepository orderItemRepository;
	private final BookRepository bookRepository;
	private final WarehouseRepository warehouseRepository;
	private final DiscountRepository discountRepository;
	private final PricingService pricingService;
	private final DiscountService discountService;
	private final TaxService taxService;
	private final InventoryService inventoryService;
	private final SalesTransactionService salesTransactionService;
	private final CustomerRepository customerRepository;
	private final LoyaltyService loyaltyService;

	public SalesOrderService(SalesOrderRepository salesOrderRepository,
							 OrderItemRepository orderItemRepository,
							 BookRepository bookRepository,
							 WarehouseRepository warehouseRepository,
							 DiscountRepository discountRepository,
							 PricingService pricingService,
							 DiscountService discountService,
							 TaxService taxService,
							 InventoryService inventoryService,
							 SalesTransactionService salesTransactionService,
							 CustomerRepository customerRepository,
							 LoyaltyService loyaltyService) {
		this.salesOrderRepository = salesOrderRepository;
		this.orderItemRepository = orderItemRepository;
		this.bookRepository = bookRepository;
		this.warehouseRepository = warehouseRepository;
		this.discountRepository = discountRepository;
		this.pricingService = pricingService;
		this.discountService = discountService;
		this.taxService = taxService;
		this.inventoryService = inventoryService;
		this.salesTransactionService = salesTransactionService;
		this.customerRepository = customerRepository;
		this.loyaltyService = loyaltyService;
	}

	public List<SalesOrderResponse> findAll() {
		return salesOrderRepository.findAll().stream()
				.map(SalesOrderResponse::from)
				.collect(Collectors.toList());
	}

	public SalesOrderResponse findById(Long id) {
		SalesOrder order = salesOrderRepository.findById(id)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + id));
		return SalesOrderResponse.from(order);
	}

	public SalesOrderResponse findByOrderNumber(String orderNumber) {
		SalesOrder order = salesOrderRepository.findByOrderNumber(orderNumber)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));
		return SalesOrderResponse.from(order);
	}

	public List<SalesOrderResponse> findByStatus(OrderStatus status) {
		return salesOrderRepository.findByStatus(status).stream()
				.map(SalesOrderResponse::from)
				.collect(Collectors.toList());
	}

	public List<SalesOrderResponse> findByDateRange(LocalDateTime start, LocalDateTime end) {
		return salesOrderRepository.findByOrderDateBetween(start, end).stream()
				.map(SalesOrderResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public SalesOrderResponse createOrder(CreateOrderRequest request) {
		SalesOrder order = new SalesOrder();
		order.setOrderNumber(OrderNumberGenerator.generate());
		order.setStatus(OrderStatus.DRAFT);
		order.setCustomerId(request.customerId());
		order.setCustomerName(request.customerName());
		order.setCustomerEmail(request.customerEmail());
		order.setCurrency(request.currency());
		order.setTaxCountry(request.taxCountry());
		order.setTaxState(request.taxState());
		order.setNotes(request.notes());

		if (request.customerId() != null && !request.customerId().isEmpty()) {
			customerRepository.findByCustomerId(request.customerId())
					.ifPresent(order::setCustomer);
		}

		order = salesOrderRepository.save(order);
		return SalesOrderResponse.from(order);
	}

	@Transactional
	public SalesOrderResponse addItem(Long orderId, AddOrderItemRequest request) {
		SalesOrder order = salesOrderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

		if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.PENDING) {
			throw new InvalidOrderStatusException("Cannot add items to order in status: " + order.getStatus());
		}

		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + request.bookId()));

		Warehouse warehouse = null;
		if (request.warehouseId() != null) {
			warehouse = warehouseRepository.findById(request.warehouseId())
					.orElseThrow(() -> new NoSuchElementException("Warehouse not found: " + request.warehouseId()));
		}

		PriceType priceType = request.priceType() != null ? request.priceType() : PriceType.RETAIL;
		BigDecimal unitPrice = pricingService.getCurrentPrice(request.bookId(), priceType).amount();

		OrderItem item = new OrderItem();
		item.setOrder(order);
		item.setBook(book);
		item.setWarehouse(warehouse);
		item.setQuantity(request.quantity());
		item.setUnitPrice(unitPrice);
		item.setLineTotal(unitPrice.multiply(new BigDecimal(request.quantity())));

		orderItemRepository.save(item);
		order.getItems().add(item);

		calculateTotals(order);
		order = salesOrderRepository.save(order);

		return SalesOrderResponse.from(order);
	}

	@Transactional
	public SalesOrderResponse removeItem(Long orderId, Long itemId) {
		SalesOrder order = salesOrderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

		if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.PENDING) {
			throw new InvalidOrderStatusException("Cannot remove items from order in status: " + order.getStatus());
		}

		OrderItem item = orderItemRepository.findById(itemId)
				.orElseThrow(() -> new NoSuchElementException("Order item not found: " + itemId));

		if (!item.getOrder().getId().equals(orderId)) {
			throw new IllegalArgumentException("Item does not belong to this order");
		}

		order.getItems().remove(item);
		orderItemRepository.delete(item);

		calculateTotals(order);
		order = salesOrderRepository.save(order);

		return SalesOrderResponse.from(order);
	}

	@Transactional
	public SalesOrderResponse applyDiscount(Long orderId, String discountCode) {
		SalesOrder order = salesOrderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

		if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.PENDING) {
			throw new InvalidOrderStatusException("Cannot apply discount to order in status: " + order.getStatus());
		}

		Set<Long> bookIds = order.getItems().stream()
				.map(item -> item.getBook().getId())
				.collect(Collectors.toSet());

		discountService.validateDiscount(discountCode, order.getSubtotal(), bookIds);

		Discount discount = discountRepository.findByCodeAndActiveTrue(discountCode)
				.orElseThrow(() -> new NoSuchElementException("Discount not found: " + discountCode));

		order.setAppliedDiscount(discount);

		calculateTotals(order);
		order = salesOrderRepository.save(order);

		return SalesOrderResponse.from(order);
	}

	@Transactional
	public SalesOrderResponse updateStatus(Long orderId, OrderStatus newStatus) {
		SalesOrder order = salesOrderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

		validateStatusTransition(order.getStatus(), newStatus);

		order.setStatus(newStatus);
		order = salesOrderRepository.save(order);

		return SalesOrderResponse.from(order);
	}

	@Transactional
	public SalesOrderResponse confirmOrder(Long orderId) {
		SalesOrder order = salesOrderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

		if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.PENDING) {
			throw new InvalidOrderStatusException("Cannot confirm order in status: " + order.getStatus());
		}

		if (order.getItems().isEmpty()) {
			throw new IllegalStateException("Cannot confirm order with no items");
		}

		for (OrderItem item : order.getItems()) {
			if (item.getWarehouse() != null) {
				inventoryService.reserveStock(item.getBook().getId(), item.getWarehouse().getId(), item.getQuantity());
			}
		}

		if (order.getAppliedDiscount() != null) {
			Set<Long> bookIds = order.getItems().stream()
					.map(item -> item.getBook().getId())
					.collect(Collectors.toSet());
			discountService.applyDiscount(order.getAppliedDiscount().getCode(), order.getSubtotal(), bookIds);
		}

		order.setStatus(OrderStatus.CONFIRMED);
		order = salesOrderRepository.save(order);

		return SalesOrderResponse.from(order);
	}

	@Transactional
	public SalesOrderResponse completeOrder(Long orderId) {
		SalesOrder order = salesOrderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

		if (order.getStatus() != OrderStatus.CONFIRMED && order.getStatus() != OrderStatus.PROCESSING) {
			throw new InvalidOrderStatusException("Cannot complete order in status: " + order.getStatus());
		}

		for (OrderItem item : order.getItems()) {
			if (item.getWarehouse() != null) {
				inventoryService.commitReservedStock(item.getBook().getId(), item.getWarehouse().getId(), item.getQuantity());
			}
		}

		salesTransactionService.recordTransactions(order);

		order.setStatus(OrderStatus.COMPLETED);
		order = salesOrderRepository.save(order);

		if (order.getCustomer() != null) {
			Customer customer = order.getCustomer();
			customer.setTotalSpent(customer.getTotalSpent().add(order.getTotalAmount()));
			customer.setTotalOrders(customer.getTotalOrders() + 1);
			customer.setLastPurchaseDate(LocalDateTime.now());
			customerRepository.save(customer);

			Integer pointsEarned = loyaltyService.calculatePointsForPurchase(order.getTotalAmount());
			loyaltyService.earnPoints(customer.getId(), pointsEarned, 
					"Points earned from order " + order.getOrderNumber(), order.getId());
		}

		return SalesOrderResponse.from(order);
	}

	@Transactional
	public SalesOrderResponse cancelOrder(Long orderId) {
		SalesOrder order = salesOrderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

		if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
			throw new InvalidOrderStatusException("Cannot cancel order in status: " + order.getStatus());
		}

		if (order.getStatus() == OrderStatus.CONFIRMED || order.getStatus() == OrderStatus.PROCESSING) {
			for (OrderItem item : order.getItems()) {
				if (item.getWarehouse() != null) {
					inventoryService.releaseReservedStock(item.getBook().getId(), item.getWarehouse().getId(), item.getQuantity());
				}
			}
		}

		order.setStatus(OrderStatus.CANCELLED);
		order = salesOrderRepository.save(order);

		return SalesOrderResponse.from(order);
	}

	public PriceCalculationResponse calculatePriceBreakdown(Long orderId) {
		SalesOrder order = salesOrderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

		return new PriceCalculationResponse(
				order.getSubtotal(),
				order.getDiscountAmount(),
				order.getAppliedDiscount() != null ? order.getAppliedDiscount().getCode() : null,
				order.getTaxAmount(),
				order.getTotalAmount(),
				order.getCurrency()
		);
	}

	private void calculateTotals(SalesOrder order) {
		BigDecimal subtotal = order.getItems().stream()
				.map(item -> item.getUnitPrice().multiply(new BigDecimal(item.getQuantity())))
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		order.setSubtotal(subtotal);

		BigDecimal discountAmount = BigDecimal.ZERO;
		if (order.getAppliedDiscount() != null) {
			discountAmount = discountService.calculateDiscountAmount(order.getAppliedDiscount(), subtotal);
		}
		order.setDiscountAmount(discountAmount);

		BigDecimal taxableAmount = subtotal.subtract(discountAmount);
		BigDecimal taxAmount = BigDecimal.ZERO;
		if (order.getTaxCountry() != null) {
			taxAmount = taxService.calculateTax(taxableAmount, order.getTaxCountry(), order.getTaxState());
		}
		order.setTaxAmount(taxAmount);

		BigDecimal totalAmount = taxableAmount.add(taxAmount);
		order.setTotalAmount(totalAmount);
	}

	private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
		if (currentStatus == newStatus) {
			return;
		}

		switch (currentStatus) {
			case DRAFT:
				if (newStatus != OrderStatus.PENDING && newStatus != OrderStatus.CONFIRMED && newStatus != OrderStatus.CANCELLED) {
					throw new InvalidOrderStatusException("Invalid status transition from DRAFT to " + newStatus);
				}
				break;
			case PENDING:
				if (newStatus != OrderStatus.CONFIRMED && newStatus != OrderStatus.CANCELLED) {
					throw new InvalidOrderStatusException("Invalid status transition from PENDING to " + newStatus);
				}
				break;
			case CONFIRMED:
				if (newStatus != OrderStatus.PROCESSING && newStatus != OrderStatus.CANCELLED) {
					throw new InvalidOrderStatusException("Invalid status transition from CONFIRMED to " + newStatus);
				}
				break;
			case PROCESSING:
				if (newStatus != OrderStatus.COMPLETED && newStatus != OrderStatus.CANCELLED) {
					throw new InvalidOrderStatusException("Invalid status transition from PROCESSING to " + newStatus);
				}
				break;
			case COMPLETED:
				if (newStatus != OrderStatus.REFUNDED) {
					throw new InvalidOrderStatusException("Invalid status transition from COMPLETED to " + newStatus);
				}
				break;
			case CANCELLED:
			case REFUNDED:
				throw new InvalidOrderStatusException("Cannot transition from " + currentStatus);
		}
	}

	public List<SalesOrderResponse> findByCustomerId(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new NoSuchElementException("Customer not found: " + customerId));

		return salesOrderRepository.findByCustomerId(customerId).stream()
				.map(SalesOrderResponse::from)
				.collect(Collectors.toList());
	}
}
