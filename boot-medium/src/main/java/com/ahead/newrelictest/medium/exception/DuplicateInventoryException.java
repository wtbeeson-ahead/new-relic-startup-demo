package com.ahead.newrelictest.medium.exception;

public class DuplicateInventoryException extends RuntimeException {
	public DuplicateInventoryException(String message) {
		super(message);
	}
}
