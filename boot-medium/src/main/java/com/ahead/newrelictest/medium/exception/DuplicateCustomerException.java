package com.ahead.newrelictest.medium.exception;

public class DuplicateCustomerException extends RuntimeException {
	public DuplicateCustomerException(String message) {
		super(message);
	}
}
