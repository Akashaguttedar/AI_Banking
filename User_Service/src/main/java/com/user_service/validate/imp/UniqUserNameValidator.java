package com.user_service.validate.imp;

import com.user_service.repository.CustomerRepository;
import com.user_service.validate.UniqUserName;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UniqUserNameValidator implements ConstraintValidator<UniqUserName, String> {

	
	private final CustomerRepository customerRepository;
	
	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		
		if(value == null || value.trim().isEmpty()) {
			return true; 
			// Let @NotBlank handle this case
		}
		 
		if(customerRepository == null) {
			// This should not happen, but if it does, we consider the username valid to avoid blocking user creation
			return true;
		}
		return !customerRepository.existsByUsername(value.trim());
	}

}
