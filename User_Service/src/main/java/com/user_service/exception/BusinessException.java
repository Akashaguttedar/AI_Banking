package com.user_service.exception;

public class BusinessException extends RuntimeException {

	
	public BusinessException() {
		super("Resource not found on server");
	}
	
	public BusinessException(String message) {
		super(message);
	}
}
