package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.dto.AddCartItemRequest;
import com.ahead.newrelictest.complex.dto.UpdateCartItemRequest;
import com.ahead.newrelictest.complex.entity.Cart;
import com.ahead.newrelictest.complex.entity.CartItem;
import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.Discount;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.repository.CartRepository;
import com.ahead.newrelictest.complex.repository.CustomerRepository;
import com.ahead.newrelictest.complex.repository.DiscountRepository;
import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.ahead.newrelictest.complex.ws.CartEventBroadcaster;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.NoSuchElementException;

@Service
public class CartService {

	private final CartRepository cartRepository;
	private final CustomerRepository customerRepository;
	private final ProductRepository productRepository;
	private final OrderService orderService;
	private final CartEventBroadcaster cartEventBroadcaster;
	private final PricingService pricingService;
	private final DiscountRepository discountRepository;

	public CartService(CartRepository cartRepository,
			CustomerRepository customerRepository,
			ProductRepository productRepository,
			OrderService orderService,
			CartEventBroadcaster cartEventBroadcaster,
			PricingService pricingService,
			DiscountRepository discountRepository) {
		this.cartRepository = cartRepository;
		this.customerRepository = customerRepository;
		this.productRepository = productRepository;
		this.orderService = orderService;
		this.cartEventBroadcaster = cartEventBroadcaster;
		this.pricingService = pricingService;
		this.discountRepository = discountRepository;
	}

	public Cart getActiveCart(Long customerId) {
		return findOrCreateActiveCart(customerId);
	}

	public Cart addItem(Long customerId, AddCartItemRequest request) {
		Cart cart = findOrCreateActiveCart(customerId);

		Product product = productRepository.findById(request.productId())
				.orElseThrow(() -> new NoSuchElementException("Product not found: " + request.productId()));

		CartItem existingItem = cart.getItems().stream()
				.filter(item -> item.getProduct().getId().equals(product.getId()))
				.findFirst()
				.orElse(null);

		int requestedTotalQuantity = request.quantity() + (existingItem != null ? existingItem.getQuantity() : 0);
		if (requestedTotalQuantity > product.getStockQuantity()) {
			throw new IllegalStateException("Insufficient stock for product: " + product.getId());
		}

		if (existingItem != null) {
			existingItem.setQuantity(requestedTotalQuantity);
			existingItem.setUnitPrice(
					pricingService.calculateUnitPrice(product, cart.getCustomer(), requestedTotalQuantity).unitPrice());
		} else {
			CartItem item = new CartItem();
			item.setCart(cart);
			item.setProduct(product);
			item.setQuantity(request.quantity());
			item.setUnitPrice(
					pricingService.calculateUnitPrice(product, cart.getCustomer(), request.quantity()).unitPrice());
			cart.getItems().add(item);
		}

		cart.setUpdatedAt(Instant.now());
		Cart saved = cartRepository.save(cart);
		cartEventBroadcaster.broadcast("Cart #" + saved.getId() + " updated: added product " + product.getId());
		return saved;
	}

	public Cart updateItemQuantity(Long customerId, Long itemId, UpdateCartItemRequest request) {
		Cart cart = findOrCreateActiveCart(customerId);

		CartItem item = cart.getItems().stream()
				.filter(cartItem -> cartItem.getId().equals(itemId))
				.findFirst()
				.orElseThrow(() -> new NoSuchElementException("Cart item not found: " + itemId));

		if (request.quantity() > item.getProduct().getStockQuantity()) {
			throw new IllegalStateException("Insufficient stock for product: " + item.getProduct().getId());
		}

		item.setQuantity(request.quantity());
		item.setUnitPrice(
				pricingService.calculateUnitPrice(item.getProduct(), cart.getCustomer(), request.quantity()).unitPrice());
		cart.setUpdatedAt(Instant.now());
		Cart saved = cartRepository.save(cart);
		cartEventBroadcaster.broadcast("Cart #" + saved.getId() + " updated: item " + itemId + " quantity changed");
		return saved;
	}

	public Cart removeItem(Long customerId, Long itemId) {
		Cart cart = findOrCreateActiveCart(customerId);

		boolean removed = cart.getItems().removeIf(cartItem -> cartItem.getId().equals(itemId));
		if (!removed) {
			throw new NoSuchElementException("Cart item not found: " + itemId);
		}

		cart.setUpdatedAt(Instant.now());
		Cart saved = cartRepository.save(cart);
		cartEventBroadcaster.broadcast("Cart #" + saved.getId() + " updated: item " + itemId + " removed");
		return saved;
	}

	public Cart clearCart(Long customerId) {
		Cart cart = findOrCreateActiveCart(customerId);
		cart.getItems().clear();
		cart.setUpdatedAt(Instant.now());
		Cart saved = cartRepository.save(cart);
		cartEventBroadcaster.broadcast("Cart #" + saved.getId() + " cleared");
		return saved;
	}

	public Cart applyCoupon(Long customerId, String code) {
		Cart cart = findOrCreateActiveCart(customerId);

		Discount discount = discountRepository.findByCodeIgnoreCaseAndActiveTrue(code)
				.orElseThrow(() -> new NoSuchElementException("Discount code not found or inactive: " + code));
		if (discount.getExpiresAt() != null && Instant.now().isAfter(discount.getExpiresAt())) {
			throw new IllegalStateException("Discount code has expired: " + code);
		}
		if (discount.getMaxRedemptions() != null && discount.getRedemptionCount() >= discount.getMaxRedemptions()) {
			throw new IllegalStateException("Discount code has reached its redemption limit: " + code);
		}

		cart.setAppliedCouponCode(discount.getCode());
		cart.setUpdatedAt(Instant.now());
		Cart saved = cartRepository.save(cart);
		cartEventBroadcaster.broadcast("Cart #" + saved.getId() + " updated: coupon " + discount.getCode() + " applied");
		return saved;
	}

	public Cart removeCoupon(Long customerId) {
		Cart cart = findOrCreateActiveCart(customerId);
		cart.setAppliedCouponCode(null);
		cart.setUpdatedAt(Instant.now());
		Cart saved = cartRepository.save(cart);
		cartEventBroadcaster.broadcast("Cart #" + saved.getId() + " updated: coupon removed");
		return saved;
	}

	public Order checkout(Long customerId) {
		Cart cart = findOrCreateActiveCart(customerId);
		if (cart.getItems().isEmpty()) {
			throw new IllegalStateException("Cannot checkout an empty cart for customer: " + customerId);
		}

		Order order = orderService.createFromCart(cart);

		cart.setStatus(Cart.Status.CHECKED_OUT);
		cart.setUpdatedAt(Instant.now());
		cartRepository.save(cart);

		cartEventBroadcaster.broadcast("Cart #" + cart.getId() + " checked out as order #" + order.getId());
		return order;
	}

	private Cart findOrCreateActiveCart(Long customerId) {
		return cartRepository.findByCustomerIdAndStatus(customerId, Cart.Status.ACTIVE)
				.orElseGet(() -> {
					Customer customer = customerRepository.findById(customerId)
							.orElseThrow(() -> new NoSuchElementException("Customer not found: " + customerId));

					Cart cart = new Cart();
					cart.setCustomer(customer);
					return cartRepository.save(cart);
				});
	}

}
