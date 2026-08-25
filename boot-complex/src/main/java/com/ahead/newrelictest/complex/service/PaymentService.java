package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.dto.ChargeOrderRequest;
import com.ahead.newrelictest.complex.dto.PaymentWebhookEvent;
import com.ahead.newrelictest.complex.dto.RefundRequest;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.Payment;
import com.ahead.newrelictest.complex.entity.PaymentMethod;
import com.ahead.newrelictest.complex.entity.Refund;
import com.ahead.newrelictest.complex.gateway.GatewayAuthResult;
import com.ahead.newrelictest.complex.gateway.GatewayRefundResult;
import com.ahead.newrelictest.complex.gateway.PaymentGatewayClient;
import com.ahead.newrelictest.complex.repository.OrderRepository;
import com.ahead.newrelictest.complex.repository.PaymentMethodRepository;
import com.ahead.newrelictest.complex.repository.PaymentRepository;
import com.ahead.newrelictest.complex.repository.RefundRepository;
import com.ahead.newrelictest.complex.ws.PaymentEventBroadcaster;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PaymentService {

	private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

	private final PaymentRepository paymentRepository;
	private final RefundRepository refundRepository;
	private final OrderRepository orderRepository;
	private final PaymentMethodRepository paymentMethodRepository;
	private final PaymentGatewayClient paymentGatewayClient;
	private final PaymentEventBroadcaster paymentEventBroadcaster;
	private final OrderStatusService orderStatusService;
	private final ShipmentService shipmentService;

	public PaymentService(PaymentRepository paymentRepository,
			RefundRepository refundRepository,
			OrderRepository orderRepository,
			PaymentMethodRepository paymentMethodRepository,
			PaymentGatewayClient paymentGatewayClient,
			PaymentEventBroadcaster paymentEventBroadcaster,
			OrderStatusService orderStatusService,
			ShipmentService shipmentService) {
		this.paymentRepository = paymentRepository;
		this.refundRepository = refundRepository;
		this.orderRepository = orderRepository;
		this.paymentMethodRepository = paymentMethodRepository;
		this.paymentGatewayClient = paymentGatewayClient;
		this.paymentEventBroadcaster = paymentEventBroadcaster;
		this.orderStatusService = orderStatusService;
		this.shipmentService = shipmentService;
	}

	public List<Payment> findByOrder(Long orderId) {
		return paymentRepository.findByOrderId(orderId);
	}

	public Payment findById(Long paymentId) {
		return paymentRepository.findById(paymentId)
				.orElseThrow(() -> new NoSuchElementException("Payment not found: " + paymentId));
	}

	public Payment chargeOrder(Long orderId, ChargeOrderRequest request) {
		if (request.idempotencyKey() != null) {
			var existing = paymentRepository.findByIdempotencyKey(request.idempotencyKey());
			if (existing.isPresent()) {
				return existing.get();
			}
		}

		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new NoSuchElementException("Order not found: " + orderId));

		PaymentMethod method = resolvePaymentMethod(order, request.paymentMethodId());

		BigDecimal amount = order.getItems().stream()
				.map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		Payment payment = new Payment();
		payment.setOrder(order);
		payment.setPaymentMethod(method);
		payment.setAmount(amount);
		payment.setIdempotencyKey(request.idempotencyKey());
		payment = paymentRepository.save(payment);

		GatewayAuthResult result = paymentGatewayClient.authorizeAndCapture(amount, method.getGatewayToken());

		if (result.success()) {
			payment.setStatus(Payment.Status.CAPTURED);
			payment.setGatewayTransactionId(result.transactionId());
			orderStatusService.transition(order, Order.Status.CONFIRMED, "Payment captured");
			paymentEventBroadcaster.broadcast("Payment #" + payment.getId() + " captured for order #" + orderId);

			try {
				shipmentService.createShipment(orderId);
			} catch (RuntimeException e) {
				log.warn("Failed to auto-create shipment for order {}: {}", orderId, e.getMessage());
			}
		} else {
			payment.setStatus(Payment.Status.FAILED);
			payment.setFailureReason(result.failureReason());
			paymentEventBroadcaster.broadcast(
					"Payment #" + payment.getId() + " failed for order #" + orderId + ": " + result.failureReason());
		}

		payment.setUpdatedAt(Instant.now());
		return paymentRepository.save(payment);
	}

	public Refund refund(Long paymentId, RefundRequest request) {
		Payment payment = findById(paymentId);

		if (payment.getStatus() != Payment.Status.CAPTURED && payment.getStatus() != Payment.Status.PARTIALLY_REFUNDED) {
			throw new IllegalStateException("Payment cannot be refunded in status: " + payment.getStatus());
		}

		BigDecimal alreadyRefunded = payment.getRefunds().stream()
				.filter(r -> r.getStatus() == Refund.Status.COMPLETED)
				.map(Refund::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal remaining = payment.getAmount().subtract(alreadyRefunded);

		BigDecimal amount = request.amount() != null ? request.amount() : remaining;
		if (amount.compareTo(remaining) > 0) {
			throw new IllegalStateException("Refund amount exceeds remaining captured amount for payment: " + paymentId);
		}

		Refund refund = new Refund();
		refund.setPayment(payment);
		refund.setAmount(amount);
		refund.setReason(request.reason());

		GatewayRefundResult result = paymentGatewayClient.refund(payment.getGatewayTransactionId(), amount);

		if (result.success()) {
			refund.setStatus(Refund.Status.COMPLETED);
			refund.setGatewayRefundId(result.refundId());

			BigDecimal newRefundedTotal = alreadyRefunded.add(amount);
			payment.setStatus(newRefundedTotal.compareTo(payment.getAmount()) >= 0
					? Payment.Status.REFUNDED
					: Payment.Status.PARTIALLY_REFUNDED);
			paymentEventBroadcaster.broadcast("Payment #" + paymentId + " refunded " + amount);
		} else {
			refund.setStatus(Refund.Status.FAILED);
			paymentEventBroadcaster.broadcast("Refund failed for payment #" + paymentId);
		}

		payment.getRefunds().add(refund);
		payment.setUpdatedAt(Instant.now());
		paymentRepository.save(payment);
		return refundRepository.save(refund);
	}

	public void handleWebhookEvent(PaymentWebhookEvent event) {
		paymentRepository.findByGatewayTransactionId(event.gatewayTransactionId()).ifPresentOrElse(payment -> {
			log.info("Received webhook event {} for payment {}", event.eventType(), payment.getId());
			paymentEventBroadcaster.broadcast(
					"Webhook event " + event.eventType() + " received for payment #" + payment.getId());
		}, () -> log.warn("Received webhook event for unknown gateway transaction: {}", event.gatewayTransactionId()));
	}

	private PaymentMethod resolvePaymentMethod(Order order, Long paymentMethodId) {
		if (paymentMethodId != null) {
			PaymentMethod method = paymentMethodRepository.findById(paymentMethodId)
					.orElseThrow(() -> new NoSuchElementException("Payment method not found: " + paymentMethodId));
			if (!method.getCustomer().getId().equals(order.getCustomer().getId())) {
				throw new IllegalStateException("Payment method does not belong to the order's customer");
			}
			return method;
		}

		return paymentMethodRepository.findByCustomerIdAndIsDefaultTrue(order.getCustomer().getId())
				.orElseThrow(() -> new NoSuchElementException(
						"No default payment method for customer: " + order.getCustomer().getId()));
	}

}
