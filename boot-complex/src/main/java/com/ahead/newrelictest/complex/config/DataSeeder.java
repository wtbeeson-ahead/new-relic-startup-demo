package com.ahead.newrelictest.complex.config;

import com.ahead.newrelictest.complex.entity.Cart;
import com.ahead.newrelictest.complex.entity.CartItem;
import com.ahead.newrelictest.complex.entity.Category;
import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.Discount;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.OrderItem;
import com.ahead.newrelictest.complex.entity.PaymentMethod;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.entity.Promotion;
import com.ahead.newrelictest.complex.entity.Review;
import com.ahead.newrelictest.complex.entity.Supplier;
import com.ahead.newrelictest.complex.repository.CartRepository;
import com.ahead.newrelictest.complex.repository.CategoryRepository;
import com.ahead.newrelictest.complex.repository.CustomerRepository;
import com.ahead.newrelictest.complex.repository.DiscountRepository;
import com.ahead.newrelictest.complex.repository.OrderRepository;
import com.ahead.newrelictest.complex.repository.PaymentMethodRepository;
import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.ahead.newrelictest.complex.repository.PromotionRepository;
import com.ahead.newrelictest.complex.repository.ReviewRepository;
import com.ahead.newrelictest.complex.repository.SupplierRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
@org.springframework.core.annotation.Order(0)
public class DataSeeder implements CommandLineRunner {

	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;
	private final CustomerRepository customerRepository;
	private final CartRepository cartRepository;
	private final PaymentMethodRepository paymentMethodRepository;
	private final SupplierRepository supplierRepository;
	private final OrderRepository orderRepository;
	private final ReviewRepository reviewRepository;
	private final DiscountRepository discountRepository;
	private final PromotionRepository promotionRepository;

	public DataSeeder(CategoryRepository categoryRepository, ProductRepository productRepository,
			CustomerRepository customerRepository, CartRepository cartRepository,
			PaymentMethodRepository paymentMethodRepository, SupplierRepository supplierRepository,
			OrderRepository orderRepository, ReviewRepository reviewRepository,
			DiscountRepository discountRepository, PromotionRepository promotionRepository) {
		this.categoryRepository = categoryRepository;
		this.productRepository = productRepository;
		this.customerRepository = customerRepository;
		this.cartRepository = cartRepository;
		this.paymentMethodRepository = paymentMethodRepository;
		this.supplierRepository = supplierRepository;
		this.orderRepository = orderRepository;
		this.reviewRepository = reviewRepository;
		this.discountRepository = discountRepository;
		this.promotionRepository = promotionRepository;
	}

	@Override
	public void run(String... args) {
		Category electronics = new Category();
		electronics.setName("Electronics");
		categoryRepository.save(electronics);

		Supplier techSupplier = new Supplier();
		techSupplier.setName("Acme Tech Distributors");
		techSupplier.setContactEmail("orders@acmetech.example.com");
		techSupplier.setLeadTimeDays(5);
		supplierRepository.save(techSupplier);

		Supplier audioSupplier = new Supplier();
		audioSupplier.setName("SoundWave Wholesale");
		audioSupplier.setContactEmail("sales@soundwavewholesale.example.com");
		audioSupplier.setLeadTimeDays(3);
		supplierRepository.save(audioSupplier);

		Product laptop = new Product();
		laptop.setName("Laptop");
		laptop.setDescription("High-performance laptop for professionals, featuring a fast processor and long battery life.");
		laptop.setPrice(new BigDecimal("1299.99"));
		laptop.setStockQuantity(25);
		laptop.setCategory(electronics);
		laptop.setReorderThreshold(10);
		laptop.setReorderQuantity(20);
		laptop.setPreferredSupplier(techSupplier);
		productRepository.save(laptop);

		Product headphones = new Product();
		headphones.setName("Headphones");
		headphones.setDescription("Noise-cancelling wireless headphones with premium sound quality.");
		headphones.setPrice(new BigDecimal("199.99"));
		// Seeded below its reorder threshold to demonstrate an alert/reorder trigger on startup.
		headphones.setStockQuantity(4);
		headphones.setCategory(electronics);
		headphones.setReorderThreshold(10);
		headphones.setReorderQuantity(50);
		headphones.setPreferredSupplier(audioSupplier);
		productRepository.save(headphones);

		Customer customer = new Customer();
		customer.setName("Jordan Smith");
		customer.setEmail("jordan.smith@example.com");
		customer.setTier(Customer.Tier.GOLD);
		customer.setMarketingEnabled(true);
		customerRepository.save(customer);

		Cart cart = new Cart();
		cart.setCustomer(customer);

		CartItem cartItem = new CartItem();
		cartItem.setCart(cart);
		cartItem.setProduct(headphones);
		cartItem.setQuantity(1);
		cartItem.setUnitPrice(headphones.getPrice());
		cart.getItems().add(cartItem);

		cartRepository.save(cart);

		PaymentMethod paymentMethod = new PaymentMethod();
		paymentMethod.setCustomer(customer);
		paymentMethod.setType(PaymentMethod.Type.CARD);
		paymentMethod.setBrand("Visa");
		paymentMethod.setLast4("4242");
		paymentMethod.setExpiryMonth(12);
		paymentMethod.setExpiryYear(2030);
		paymentMethod.setGatewayToken("tok_" + UUID.randomUUID());
		paymentMethod.setDefault(true);
		paymentMethodRepository.save(paymentMethod);

		Order order = new Order();
		order.setCustomer(customer);
		order.setStatus(Order.Status.DELIVERED);

		OrderItem orderItem = new OrderItem();
		orderItem.setOrder(order);
		orderItem.setProduct(laptop);
		orderItem.setQuantity(1);
		orderItem.setUnitPrice(laptop.getPrice());
		order.getItems().add(orderItem);

		orderRepository.save(order);

		Review review = new Review();
		review.setProduct(laptop);
		review.setCustomer(customer);
		review.setRating(5);
		review.setTitle("Excellent laptop");
		review.setComment("Fast, reliable, and the battery life is fantastic for a full workday.");
		review.setVerifiedPurchase(true);
		review.setStatus(Review.Status.VISIBLE);
		reviewRepository.save(review);

		laptop.setAverageRating(review.getRating());
		laptop.setReviewCount(1);
		productRepository.save(laptop);

		Discount welcomeDiscount = new Discount();
		welcomeDiscount.setCode("WELCOME10");
		welcomeDiscount.setType(Discount.Type.PERCENTAGE);
		welcomeDiscount.setValue(new BigDecimal("10"));
		discountRepository.save(welcomeDiscount);

		Promotion headphonesSale = new Promotion();
		headphonesSale.setName("Headphones Flash Sale");
		headphonesSale.setType(Promotion.Type.TIME_LIMITED_SALE);
		headphonesSale.setProduct(headphones);
		headphonesSale.setDiscountType(Promotion.DiscountType.PERCENTAGE);
		headphonesSale.setValue(new BigDecimal("15"));
		headphonesSale.setStartsAt(Instant.now().minus(1, ChronoUnit.DAYS));
		headphonesSale.setEndsAt(Instant.now().plus(7, ChronoUnit.DAYS));
		promotionRepository.save(headphonesSale);

		Promotion laptopBulkDiscount = new Promotion();
		laptopBulkDiscount.setName("Laptop Bulk Discount");
		laptopBulkDiscount.setType(Promotion.Type.BULK_QUANTITY);
		laptopBulkDiscount.setProduct(laptop);
		laptopBulkDiscount.setDiscountType(Promotion.DiscountType.PERCENTAGE);
		laptopBulkDiscount.setValue(new BigDecimal("5"));
		laptopBulkDiscount.setMinQuantity(3);
		promotionRepository.save(laptopBulkDiscount);
	}

}
