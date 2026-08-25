package com.ahead.newrelictest.complex.shipping;

import com.ahead.newrelictest.complex.entity.Shipment;

import java.time.Instant;

public record CarrierLabelResult(
		Shipment.Carrier carrier,
		String trackingNumber,
		Instant estimatedDeliveryAt
) {
}
