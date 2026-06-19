package com.user_service.validate;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jakarta.validation.Payload;
import com.user_service.validate.imp.UniqUserNameValidator;

import jakarta.validation.Constraint;

@Target({ElementType.FIELD,ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented()
@Constraint(validatedBy = UniqUserNameValidator.class)
public @interface UniqUserName {

	String message() default "User name is already exist";
	Class<?>[] groups() default {};
	Class<? extends Payload>[] payload() default {};
}
