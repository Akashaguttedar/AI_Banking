package com.user_service.entity.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerUpdateReques {

	    @Size(min = 2, max = 100,
	          message = "First name must be between 2 and 100 characters")
	    
	    private String firstName;
	    
	    @Size(min = 2, max = 100,
	          message = "Last name must be between 2 and 100 characters")
	  
	    private String lastName;

	    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Valid 10-digit Indian mobile required")
		private String phone;
	    
	    @Size(min = 10, max = 500,
	          message = "Address must be between 10 and 500 characters")
	    private String address;

	    @Size(min = 2, max = 100,
	          message = "City must be between 2 and 100 characters")
	    private String city;

	    @Size(min = 2, max = 100,
	          message = "State must be between 2 and 100 characters")
	    private String state;

	    @Pattern(regexp = "^[1-9][0-9]{5}$",
	             message = "Invalid PIN code")
	    private String pinCode;
	
}
