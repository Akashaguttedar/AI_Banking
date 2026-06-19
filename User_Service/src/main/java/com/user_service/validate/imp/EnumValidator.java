package com.user_service.validate.imp;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.user_service.validate.ValidEnum;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EnumValidator implements ConstraintValidator<ValidEnum, String>{
	private List<String> accepted;
	
	@Override
	public void initialize(ValidEnum a){
		accepted=Arrays.stream(a.enumClass().getEnumConstants()) 
				.map(Enum::name).collect(Collectors.toList());
	}
	@Override
	public boolean isValid(String v, ConstraintValidatorContext ctx) {
		if(v==null||v.isBlank()) return true; 
		
		if(!accepted.contains(v.toUpperCase())){ 
			ctx.disableDefaultConstraintViolation(); 
			ctx.buildConstraintViolationWithTemplate("Must be one of: "+accepted)
			.addConstraintViolation(); 
			return false;
			} 
		
		return true;
			
	
	}




}
