package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.OrderStatusHistory;
import com.ahead.newrelictest.complex.repository.OrderRepository;
import com.ahead.newrelictest.complex.repository.OrderStatusHistoryRepository;
import com.ahead.newrelictest.complex.ws.OrderEventBroadcaster;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class OrderStatusService {

	private static final Map<Order.Status, Set<Order.Status>> ALLOWED_TRANSITIONS = new EnumMap<>(Order.Status.class);

	static {
		ALLOWED_TRANSITIONS.put(Order.Status.PENDING, EnumSet.of(Order.Status.CONFIRMED, Order.Status.CANCELLED));
		ALLOWED_TRANSITIONS.put(Order.Status.CONFIRMED, EnumSet.of(Order.Status.SHIPPED, Order.Status.CANCELLED));
		ALLOWED_TRANSITIONS.put(Order.Status.SHIPPED, EnumSet.of(Order.Status.DELIVERED));
		ALLOWED_TRANSITIONS.put(Order.Status.DELIVERED, EnumSet.noneOf(Order.Status.class));
		ALLOWED_TRANSITIONS.put(Order.Status.CANCELLED, EnumSet.noneOf(Order.Status.class));
	}

	private final OrderRepository orderRepository;
	private final OrderStatusHistoryRepository orderStatusHistoryRepository;
	private final OrderEventBroadcaster orderEventBroadcaster;
	private final EmailNotificationService emailNotificationService;

	private static final Set<Order.Status> EMAIL_NOTIFIED_STATUSES = EnumSet.of(Order.Status.CONFIRMED,
			Order.Status.CANCELLED);

	public OrderStatusService(OrderRepository orderRepository,
			OrderStatusHistoryRepository orderStatusHistoryRepository,
			OrderEventBroadcaster orderEventBroadcaster,
			EmailNotificationService emailNotificationService) {
		this.orderRepository = orderRepository;
		this.orderStatusHistoryRepository = orderStatusHistoryRepository;
		this.orderEventBroadcaster = orderEventBroadcaster;
		this.emailNotificationService = emailNotificationService;
	}

	public void recordInitial(Order order) {
		OrderStatusHistory history = new OrderStatusHistory();
		history.setOrder(order);
		history.setFromStatus(null);
		history.setToStatus(order.getStatus());
		history.setNote("Order placed");
		orderStatusHistoryRepository.save(history);
	}

	public Order transition(Long orderId, Order.Status newStatus, String note) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new NoSuchElementException("Order not found: " + orderId));
		return transition(order, newStatus, note);
	}

	public Order transition(Order order, Order.Status newStatus, String note) {
		Order.Status currentStatus = order.getStatus();
		Set<Order.Status> allowed = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of());
		if (!allowed.contains(newStatus)) {
			throw new IllegalStateException(
					"Cannot transition order " + order.getId() + " from " + currentStatus + " to " + newStatus);
		}

		order.setStatus(newStatus);
		Order saved = orderRepository.save(order);

		OrderStatusHistory history = new OrderStatusHistory();
		history.setOrder(saved);
		history.setFromStatus(currentStatus);
		history.setToStatus(newStatus);
		history.setNote(note);
		orderStatusHistoryRepository.save(history);

		orderEventBroadcaster.broadcast("Order #" + saved.getId() + " status changed: " + currentStatus + " -> "
				+ newStatus + (note != null ? " (" + note + ")" : ""));

		if (EMAIL_NOTIFIED_STATUSES.contains(newStatus)) {
			emailNotificationService.sendOrderStatusUpdate(saved, note);
		}

		return saved;
	}

	public List<OrderStatusHistory> history(Long orderId) {
		return orderStatusHistoryRepository.findByOrderIdOrderByChangedAtAsc(orderId);
	}

}
