package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.dto.RefundRequest;
import com.ahead.newrelictest.complex.dto.ReturnRequestDto;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.OrderItem;
import com.ahead.newrelictest.complex.entity.Payment;
import com.ahead.newrelictest.complex.entity.Refund;
import com.ahead.newrelictest.complex.entity.ReturnRequest;
import com.ahead.newrelictest.complex.entity.ReturnRequestItem;
import com.ahead.newrelictest.complex.repository.OrderRepository;
import com.ahead.newrelictest.complex.repository.PaymentRepository;
import com.ahead.newrelictest.complex.repository.ReturnRequestRepository;
import com.ahead.newrelictest.complex.ws.ReturnEventBroadcaster;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ReturnService {

	private final ReturnRequestRepository returnRequestRepository;
	private final OrderRepository orderRepository;
	private final PaymentRepository paymentRepository;
	private final ProductService productService;
	private final PaymentService paymentService;
	private final ReturnEventBroadcaster returnEventBroadcaster;
	private final EmailNotificationService emailNotificationService;

	public ReturnService(ReturnRequestRepository returnRequestRepository, OrderRepository orderRepository,
			PaymentRepository paymentRepository, ProductService productService, PaymentService paymentService,
			ReturnEventBroadcaster returnEventBroadcaster, EmailNotificationService emailNotificationService) {
		this.returnRequestRepository = returnRequestRepository;
		this.orderRepository = orderRepository;
		this.paymentRepository = paymentRepository;
		this.productService = productService;
		this.paymentService = paymentService;
		this.returnEventBroadcaster = returnEventBroadcaster;
		this.emailNotificationService = emailNotificationService;
	}

	public List<ReturnRequest> findByOrder(Long orderId) {
		return returnRequestRepository.findByOrderId(orderId);
	}

	public List<ReturnRequest> findAll(ReturnRequest.Status status) {
		return status != null ? returnRequestRepository.findByStatus(status) : returnRequestRepository.findAll();
	}

	public ReturnRequest findById(Long id) {
		return returnRequestRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Return request not found: " + id));
	}

	public ReturnRequest createReturnRequest(Long orderId, ReturnRequestDto request) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new NoSuchElementException("Order not found: " + orderId));

		if (order.getStatus() != Order.Status.DELIVERED) {
			throw new IllegalStateException(
					"Order " + orderId + " must be delivered before a return can be requested");
		}

		ReturnRequest returnRequest = new ReturnRequest();
		returnRequest.setOrder(order);
		returnRequest.setReason(request.reason());

		for (ReturnRequestDto.ReturnItemRequest itemRequest : request.items()) {
			OrderItem orderItem = order.getItems().stream()
					.filter(item -> item.getId().equals(itemRequest.orderItemId()))
					.findFirst()
					.orElseThrow(() -> new NoSuchElementException(
							"Order item " + itemRequest.orderItemId() + " does not belong to order " + orderId));

			int alreadyRequested = alreadyRequestedQuantity(orderId, orderItem.getId());
			if (itemRequest.quantity() <= 0
					|| itemRequest.quantity() + alreadyRequested > orderItem.getQuantity()) {
				throw new IllegalStateException(
						"Requested return quantity exceeds purchased quantity for order item "
								+ orderItem.getId());
			}

			ReturnRequestItem returnItem = new ReturnRequestItem();
			returnItem.setReturnRequest(returnRequest);
			returnItem.setOrderItem(orderItem);
			returnItem.setQuantity(itemRequest.quantity());
			returnRequest.getItems().add(returnItem);
		}

		ReturnRequest saved = returnRequestRepository.save(returnRequest);
		returnEventBroadcaster.broadcast("Return request #" + saved.getId() + " requested for order #" + orderId);
		return saved;
	}

	public ReturnRequest approve(Long id) {
		ReturnRequest returnRequest = requireStatus(id, ReturnRequest.Status.REQUESTED);
		returnRequest.setStatus(ReturnRequest.Status.APPROVED);
		returnRequest.setUpdatedAt(Instant.now());
		ReturnRequest saved = returnRequestRepository.save(returnRequest);
		returnEventBroadcaster.broadcast("Return request #" + id + " approved");
		emailNotificationService.sendReturnStatusUpdate(saved);
		return saved;
	}

	public ReturnRequest reject(Long id, String note) {
		ReturnRequest returnRequest = requireStatus(id, ReturnRequest.Status.REQUESTED);
		returnRequest.setStatus(ReturnRequest.Status.REJECTED);
		if (note != null && !note.isBlank()) {
			returnRequest.setReason(returnRequest.getReason() + " | Rejected: " + note);
		}
		returnRequest.setUpdatedAt(Instant.now());
		ReturnRequest saved = returnRequestRepository.save(returnRequest);
		returnEventBroadcaster.broadcast("Return request #" + id + " rejected");
		emailNotificationService.sendReturnStatusUpdate(saved);
		return saved;
	}

	public ReturnRequest markReceived(Long id) {
		ReturnRequest returnRequest = requireStatus(id, ReturnRequest.Status.APPROVED);

		for (ReturnRequestItem item : returnRequest.getItems()) {
			productService.adjustStock(item.getOrderItem().getProduct().getId(), item.getQuantity());
		}

		returnRequest.setStatus(ReturnRequest.Status.RECEIVED);
		returnRequest.setUpdatedAt(Instant.now());
		ReturnRequest saved = returnRequestRepository.save(returnRequest);
		returnEventBroadcaster.broadcast("Return request #" + id + " received");
		emailNotificationService.sendReturnStatusUpdate(saved);
		return saved;
	}

	public ReturnRequest refund(Long id) {
		ReturnRequest returnRequest = requireStatus(id, ReturnRequest.Status.RECEIVED);

		BigDecimal amount = returnRequest.getItems().stream()
				.map(item -> item.getOrderItem().getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		List<Payment> payments = paymentRepository.findByOrderId(returnRequest.getOrder().getId());
		Payment payment = payments.stream()
				.filter(p -> p.getStatus() == Payment.Status.CAPTURED || p.getStatus() == Payment.Status.PARTIALLY_REFUNDED)
				.findFirst()
				.orElseThrow(() -> new NoSuchElementException(
						"No refundable payment found for order " + returnRequest.getOrder().getId()));

		Refund refund = paymentService.refund(payment.getId(),
				new RefundRequest(amount, "Return #" + id + (returnRequest.getReason() != null ? ": " + returnRequest.getReason() : "")));

		returnRequest.setRefund(refund);
		returnRequest.setStatus(ReturnRequest.Status.REFUNDED);
		returnRequest.setUpdatedAt(Instant.now());
		ReturnRequest saved = returnRequestRepository.save(returnRequest);
		returnEventBroadcaster.broadcast("Return request #" + id + " refunded");
		emailNotificationService.sendReturnStatusUpdate(saved);
		return saved;
	}

	private int alreadyRequestedQuantity(Long orderId, Long orderItemId) {
		return returnRequestRepository.findByOrderId(orderId).stream()
				.filter(rr -> rr.getStatus() != ReturnRequest.Status.REJECTED)
				.flatMap(rr -> rr.getItems().stream())
				.filter(item -> item.getOrderItem().getId().equals(orderItemId))
				.mapToInt(ReturnRequestItem::getQuantity)
				.sum();
	}

	private ReturnRequest requireStatus(Long id, ReturnRequest.Status expected) {
		ReturnRequest returnRequest = findById(id);
		if (returnRequest.getStatus() != expected) {
			throw new IllegalStateException(
					"Return request " + id + " must be in status " + expected + " but is " + returnRequest.getStatus());
		}
		return returnRequest;
	}

}
