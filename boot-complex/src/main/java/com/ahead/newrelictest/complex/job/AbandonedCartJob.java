package com.ahead.newrelictest.complex.job;

import com.ahead.newrelictest.complex.entity.Cart;
import com.ahead.newrelictest.complex.repository.CartRepository;
import com.ahead.newrelictest.complex.ws.CartEventBroadcaster;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class AbandonedCartJob implements Job {

	private static final Logger log = LoggerFactory.getLogger(AbandonedCartJob.class);

	@Autowired
	private CartRepository cartRepository;

	@Autowired
	private CartEventBroadcaster cartEventBroadcaster;

	@Value("${app.cart.abandoned-threshold-minutes:60}")
	private long abandonedThresholdMinutes;

	@Override
	public void execute(JobExecutionContext context) {
		Instant threshold = Instant.now().minus(abandonedThresholdMinutes, ChronoUnit.MINUTES);
		List<Cart> staleCarts = cartRepository.findByStatusAndUpdatedAtBefore(Cart.Status.ACTIVE, threshold);

		for (Cart cart : staleCarts) {
			cart.setStatus(Cart.Status.ABANDONED);
			cart.setUpdatedAt(Instant.now());
			cartRepository.save(cart);

			log.info("Cart {} for customer {} marked abandoned", cart.getId(), cart.getCustomer().getId());
			cartEventBroadcaster.broadcast("Cart #" + cart.getId() + " marked abandoned for customer "
					+ cart.getCustomer().getName());
		}
	}

}
