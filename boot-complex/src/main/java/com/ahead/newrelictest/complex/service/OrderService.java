package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.dto.OrderHistoryRequest;
import com.ahead.newrelictest.complex.dto.OrderItemRequest;
import com.ahead.newrelictest.complex.dto.OrderRequest;
import com.ahead.newrelictest.complex.entity.Cart;
import com.ahead.newrelictest.complex.entity.CartItem;
import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.OrderItem;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.repository.CustomerRepository;
import com.ahead.newrelictest.complex.repository.OrderRepository;
import com.ahead.newrelictest.complex.repository.OrderSpecifications;
import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.ahead.newrelictest.complex.ws.OrderEventBroadcaster;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final CustomerRepository customerRepository;
	private final ProductRepository productRepository;
	private final ProductService productService;
	private final OrderEventBroadcaster orderEventBroadcaster;
	private final OrderStatusService orderStatusService;
	private final PricingService pricingService;
	private final EmailNotificationService emailNotificationService;

	public OrderService(OrderRepository orderRepository,
			CustomerRepository customerRepository,
			ProductRepository productRepository,
			ProductService productService,
			OrderEventBroadcaster orderEventBroadcaster,
			OrderStatusService orderStatusService,
			PricingService pricingService,
			EmailNotificationService emailNotificationService) {
		this.orderRepository = orderRepository;
		this.customerRepository = customerRepository;
		this.productRepository = productRepository;
		this.productService = productService;
		this.orderEventBroadcaster = orderEventBroadcaster;
		this.orderStatusService = orderStatusService;
		this.pricingService = pricingService;
		this.emailNotificationService = emailNotificationService;
	}

	public List<Order> findAll() {
		return orderRepository.findAll();
	}

	public Order findById(Long id) {
		return orderRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Order not found: " + id));
	}

	public Order create(OrderRequest request) {
		Customer customer = customerRepository.findById(request.customerId())
				.orElseThrow(() -> new NoSuchElementException("Customer not found: " + request.customerId()));

		Order order = buildOrder(customer, request.items(), request.couponCode());

		Order saved = orderRepository.save(order);
		orderStatusService.recordInitial(saved);
		orderEventBroadcaster.broadcast("Order #" + saved.getId() + " placed for customer " + customer.getName());
		emailNotificationService.sendOrderConfirmation(saved);
		return saved;
	}

	public Order createFromCart(Cart cart) {
		Customer customer = cart.getCustomer();

		List<OrderItemRequest> lineItems = cart.getItems().stream()
				.map(item -> new OrderItemRequest(item.getProduct().getId(), item.getQuantity()))
				.toList();

		Order order = buildOrder(customer, lineItems, cart.getAppliedCouponCode());

		Order saved = orderRepository.save(order);
		orderStatusService.recordInitial(saved);
		orderEventBroadcaster.broadcast("Order #" + saved.getId() + " placed for customer " + customer.getName()
				+ " from cart checkout");
		emailNotificationService.sendOrderConfirmation(saved);
		return saved;
	}

	private static final Set<Order.Status> CANCELLABLE_STATUSES = Set.of(Order.Status.PENDING, Order.Status.CONFIRMED);

	public List<Order> search(OrderHistoryRequest request) {
		return orderRepository.findAll(OrderSpecifications.build(request), Sort.by(Sort.Direction.DESC, "placedAt"));
	}

	public Order cancel(Long orderId) {
		Order order = findById(orderId);
		if (!CANCELLABLE_STATUSES.contains(order.getStatus())) {
			throw new IllegalStateException(
					"Order " + orderId + " cannot be cancelled in status: " + order.getStatus());
		}

		for (OrderItem item : order.getItems()) {
			productService.adjustStock(item.getProduct().getId(), item.getQuantity());
		}

		return orderStatusService.transition(order, Order.Status.CANCELLED, "Order cancelled by customer");
	}

	private Order buildOrder(Customer customer, List<OrderItemRequest> lineItems, String couponCode) {
		Order order = new Order();
		order.setCustomer(customer);

		BigDecimal subtotal = BigDecimal.ZERO;

		for (OrderItemRequest lineItem : lineItems) {
			Product product = productRepository.findById(lineItem.productId())
					.orElseThrow(() -> new NoSuchElementException("Product not found: " + lineItem.productId()));

			BigDecimal unitPrice = pricingService.calculateUnitPrice(product, customer, lineItem.quantity())
					.unitPrice();

			OrderItem item = new OrderItem();
			item.setProduct(product);
			item.setQuantity(lineItem.quantity());
			item.setUnitPrice(unitPrice);
			item.setOrder(order);
			order.getItems().add(item);

			subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(lineItem.quantity())));

			productService.adjustStock(product.getId(), -lineItem.quantity());
		}

		order.setSubtotal(subtotal);

		BigDecimal discountTotal = BigDecimal.ZERO;
		if (couponCode != null && !couponCode.isBlank()) {
			PricingService.CouponResult couponResult = pricingService.applyCoupon(couponCode, customer, subtotal);
			discountTotal = couponResult.discountAmount();
			order.setAppliedCouponCode(couponResult.code());
		}

		order.setDiscountTotal(discountTotal);
		order.setTotal(subtotal.subtract(discountTotal));

		return order;
	}

}
