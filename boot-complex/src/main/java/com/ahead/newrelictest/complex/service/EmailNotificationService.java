package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.EmailLog;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.OrderItem;
import com.ahead.newrelictest.complex.entity.ReturnRequest;
import com.ahead.newrelictest.complex.entity.Shipment;
import com.ahead.newrelictest.complex.repository.EmailLogRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Map;

@Service
public class EmailNotificationService {

	private final JavaMailSender mailSender;
	private final TemplateEngine templateEngine;
	private final EmailLogRepository emailLogRepository;

	@Value("${app.email.enabled:true}")
	private boolean emailEnabled;

	@Value("${app.email.from}")
	private String fromAddress;

	public EmailNotificationService(JavaMailSender mailSender, TemplateEngine templateEngine,
			EmailLogRepository emailLogRepository) {
		this.mailSender = mailSender;
		this.templateEngine = templateEngine;
		this.emailLogRepository = emailLogRepository;
	}

	@Async
	public void sendOrderConfirmation(Order order) {
		Customer customer = order.getCustomer();
		if (!customer.isOrderUpdatesEnabled()) {
			logSkipped(customer.getEmail(), "Order Confirmation", EmailLog.Category.ORDER_CONFIRMATION);
			return;
		}

		Map<String, Object> vars = new HashMap<>();
		vars.put("customerName", customer.getName());
		vars.put("orderId", order.getId());
		vars.put("items", order.getItems().stream().map(this::toItemView).toList());
		vars.put("subtotal", order.getSubtotal());
		vars.put("discountTotal", order.getDiscountTotal());
		vars.put("total", order.getTotal());

		send(customer.getEmail(), "Your order #" + order.getId() + " is confirmed", "email/order-confirmation", vars,
				EmailLog.Category.ORDER_CONFIRMATION);
	}

	@Async
	public void sendOrderStatusUpdate(Order order, String note) {
		Customer customer = order.getCustomer();
		if (!customer.isOrderUpdatesEnabled()) {
			logSkipped(customer.getEmail(), "Order Status Update", EmailLog.Category.ORDER_STATUS_UPDATE);
			return;
		}

		Map<String, Object> vars = new HashMap<>();
		vars.put("orderId", order.getId());
		vars.put("status", order.getStatus());
		vars.put("note", note);

		send(customer.getEmail(), "Update on your order #" + order.getId(), "email/order-status-update", vars,
				EmailLog.Category.ORDER_STATUS_UPDATE);
	}

	@Async
	public void sendShippingUpdate(Shipment shipment) {
		Customer customer = shipment.getOrder().getCustomer();
		if (!customer.isOrderUpdatesEnabled()) {
			logSkipped(customer.getEmail(), "Shipping Update", EmailLog.Category.SHIPPING_UPDATE);
			return;
		}

		Map<String, Object> vars = new HashMap<>();
		vars.put("orderId", shipment.getOrder().getId());
		vars.put("carrier", shipment.getCarrier());
		vars.put("trackingNumber", shipment.getTrackingNumber());
		vars.put("estimatedDeliveryAt", shipment.getEstimatedDeliveryAt());

		send(customer.getEmail(), "Your order #" + shipment.getOrder().getId() + " has shipped",
				"email/shipping-update", vars, EmailLog.Category.SHIPPING_UPDATE);
	}

	@Async
	public void sendDeliveryUpdate(Shipment shipment) {
		Customer customer = shipment.getOrder().getCustomer();
		if (!customer.isOrderUpdatesEnabled()) {
			logSkipped(customer.getEmail(), "Delivery Confirmation", EmailLog.Category.DELIVERY_UPDATE);
			return;
		}

		Map<String, Object> vars = new HashMap<>();
		vars.put("orderId", shipment.getOrder().getId());
		vars.put("trackingNumber", shipment.getTrackingNumber());

		send(customer.getEmail(), "Your order #" + shipment.getOrder().getId() + " was delivered",
				"email/delivery-update", vars, EmailLog.Category.DELIVERY_UPDATE);
	}

	@Async
	public void sendReturnStatusUpdate(ReturnRequest returnRequest) {
		Customer customer = returnRequest.getOrder().getCustomer();
		if (!customer.isOrderUpdatesEnabled()) {
			logSkipped(customer.getEmail(), "Return Request Update", EmailLog.Category.RETURN_UPDATE);
			return;
		}

		Map<String, Object> vars = new HashMap<>();
		vars.put("returnRequestId", returnRequest.getId());
		vars.put("orderId", returnRequest.getOrder().getId());
		vars.put("status", returnRequest.getStatus());

		send(customer.getEmail(), "Update on return request #" + returnRequest.getId(), "email/return-update", vars,
				EmailLog.Category.RETURN_UPDATE);
	}

	@Async
	public void sendMarketingEmail(Customer customer, String subject, String message) {
		if (!customer.isMarketingEnabled()) {
			logSkipped(customer.getEmail(), subject, EmailLog.Category.MARKETING);
			return;
		}

		Map<String, Object> vars = new HashMap<>();
		vars.put("subject", subject);
		vars.put("message", message);

		send(customer.getEmail(), subject, "email/marketing-campaign", vars, EmailLog.Category.MARKETING);
	}

	private Map<String, Object> toItemView(OrderItem item) {
		Map<String, Object> view = new HashMap<>();
		view.put("productName", item.getProduct().getName());
		view.put("quantity", item.getQuantity());
		view.put("unitPrice", item.getUnitPrice());
		return view;
	}

	private void send(String recipient, String subject, String templateName, Map<String, Object> vars,
			EmailLog.Category category) {
		Context context = new Context();
		context.setVariables(vars);
		String body = templateEngine.process(templateName, context);

		EmailLog log = new EmailLog();
		log.setRecipient(recipient);
		log.setSubject(subject);
		log.setCategory(category);
		log.setBody(body);

		if (!emailEnabled) {
			log.setStatus(EmailLog.Status.SKIPPED);
			emailLogRepository.save(log);
			return;
		}

		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
			helper.setTo(recipient);
			helper.setFrom(fromAddress);
			helper.setSubject(subject);
			helper.setText(body, true);
			mailSender.send(mimeMessage);
			log.setStatus(EmailLog.Status.SENT);
		} catch (Exception e) {
			log.setStatus(EmailLog.Status.FAILED);
			log.setErrorMessage(e.getMessage());
		}

		emailLogRepository.save(log);
	}

	private void logSkipped(String recipient, String subject, EmailLog.Category category) {
		EmailLog log = new EmailLog();
		log.setRecipient(recipient);
		log.setSubject(subject);
		log.setCategory(category);
		log.setStatus(EmailLog.Status.SKIPPED);
		emailLogRepository.save(log);
	}

}
