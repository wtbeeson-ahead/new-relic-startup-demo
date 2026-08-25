package com.ahead.newrelictest.medium.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderNumberGenerator {

	private static final AtomicInteger counter = new AtomicInteger(0);
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

	public static String generate() {
		String datePart = LocalDateTime.now().format(DATE_FORMATTER);
		int sequenceNumber = counter.incrementAndGet();

		return String.format("ORD-%s-%04d", datePart, sequenceNumber);
	}

	public static void reset() {
		counter.set(0);
	}
}
