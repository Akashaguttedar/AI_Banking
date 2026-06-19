package com.user_service.validate;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.user_service.validate.imp.EnumValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy=EnumValidator.class)
@Target({ElementType.FIELD,ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME) 
public @interface ValidEnum { 
	Class<? extends Enum<?>> enumClass(); 
	String message() default "Value not in allowed list"; 
	Class<?>[] groups() default {}; 
	Class<? extends Payload>[] payload() default {}; 
}