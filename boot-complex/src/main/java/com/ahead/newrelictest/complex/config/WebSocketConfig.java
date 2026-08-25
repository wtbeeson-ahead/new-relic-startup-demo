package com.ahead.newrelictest.complex.config;

import com.ahead.newrelictest.complex.ws.CartEventBroadcaster;
import com.ahead.newrelictest.complex.ws.InventoryEventBroadcaster;
import com.ahead.newrelictest.complex.ws.OrderEventBroadcaster;
import com.ahead.newrelictest.complex.ws.PaymentEventBroadcaster;
import com.ahead.newrelictest.complex.ws.ReturnEventBroadcaster;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

	private final OrderEventBroadcaster orderEventBroadcaster;
	private final CartEventBroadcaster cartEventBroadcaster;
	private final PaymentEventBroadcaster paymentEventBroadcaster;
	private final InventoryEventBroadcaster inventoryEventBroadcaster;
	private final ReturnEventBroadcaster returnEventBroadcaster;

	public WebSocketConfig(OrderEventBroadcaster orderEventBroadcaster, CartEventBroadcaster cartEventBroadcaster,
			PaymentEventBroadcaster paymentEventBroadcaster, InventoryEventBroadcaster inventoryEventBroadcaster,
			ReturnEventBroadcaster returnEventBroadcaster) {
		this.orderEventBroadcaster = orderEventBroadcaster;
		this.cartEventBroadcaster = cartEventBroadcaster;
		this.paymentEventBroadcaster = paymentEventBroadcaster;
		this.inventoryEventBroadcaster = inventoryEventBroadcaster;
		this.returnEventBroadcaster = returnEventBroadcaster;
	}

	@Override
	public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
		registry.addHandler(orderEventBroadcaster, "/ws/orders").setAllowedOrigins("*");
		registry.addHandler(cartEventBroadcaster, "/ws/carts").setAllowedOrigins("*");
		registry.addHandler(paymentEventBroadcaster, "/ws/payments").setAllowedOrigins("*");
		registry.addHandler(inventoryEventBroadcaster, "/ws/inventory").setAllowedOrigins("*");
		registry.addHandler(returnEventBroadcaster, "/ws/returns").setAllowedOrigins("*");
	}

}
