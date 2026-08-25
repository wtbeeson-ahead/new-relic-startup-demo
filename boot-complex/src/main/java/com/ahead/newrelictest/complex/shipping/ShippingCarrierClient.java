package com.ahead.newrelictest.complex.shipping;

import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.Shipment;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates a third-party shipping carrier (e.g. FedEx/UPS) without making any real
 * network calls. Randomly assigns a carrier and generates a fake tracking number.
 */
@Component
public class ShippingCarrierClient {

	public CarrierLabelResult createLabel(Order order) {
		Shipment.Carrier carrier = ThreadLocalRandom.current().nextBoolean() ? Shipment.Carrier.FEDEX : Shipment.Carrier.UPS;
		String prefix = carrier == Shipment.Carrier.FEDEX ? "FDX" : "UPS";
		String trackingNumber = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
		Instant estimatedDeliveryAt = Instant.now().plus(3 + ThreadLocalRandom.current().nextInt(3), ChronoUnit.DAYS);
		return new CarrierLabelResult(carrier, trackingNumber, estimatedDeliveryAt);
	}

}
