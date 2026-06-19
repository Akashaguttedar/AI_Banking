package com.user_service.exception;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.user_service.payload.ApiResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;


@RestControllerAdvice
public class GlobalExcveptionHandler {

	
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(MethodArgumentNotValidException ex) {
		Map<String,String> map=ex.getBindingResult().getFieldErrors().stream()
        .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
		ApiResponse<Void> failure = ApiResponse.validationError(map);
		return  ResponseEntity.status(HttpStatus.BAD_REQUEST).body(failure);
	}
	
	
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(ResourceNotFoundException ex) {
		       ApiResponse<Void> failure = ApiResponse.error(ex.getMessage());
		return  ResponseEntity.status(HttpStatus.NOT_FOUND).body(failure);
	}
	
	
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ApiResponse<Void>> customerStatusException(BusinessException ex) {
		       ApiResponse<Void> failure = ApiResponse.error(ex.getMessage());
		return  ResponseEntity.status(HttpStatus.NOT_FOUND).body(failure);
	}
	
}
