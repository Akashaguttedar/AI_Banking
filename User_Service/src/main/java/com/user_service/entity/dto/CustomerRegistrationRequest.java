package com.user_service.entity.dto;

import java.time.LocalDate;

import com.user_service.validate.UniqUserName;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CustomerRegistrationRequest {

	
	
	@NotBlank(message = "User name should not be blank")
	@Size(min = 8,max = 25,message = "min 3 char and max 25 char")
	@Pattern(regexp = "^[^\\s]+$", message = "Username must not contain spaces")
	@UniqUserName(message = "Username already exists")
    private String username;
	
	@NotBlank(message = "First name is required")
	@Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
	private String first_name;
	
	@NotBlank(message = "Last name is required") 
	@Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
	private String last_name;
	
	@NotBlank 
	@Email(message = "Valid email required")
	private String email;
	
	@NotBlank 
	@Pattern(regexp = "^[6-9]\\d{9}$", message = "Valid 10-digit Indian mobile required")
	private String phone;
	
	@NotNull
	@Past(message = "Date of birth must be in the past")
	private LocalDate datebirth;
	
	@NotBlank 
	@Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}")
	private String pan_number;
	
	@NotBlank 
	@Size(min = 12, max = 12)
	private String adhar_number;
	
    private AddressRequest addressRequest;
	
}
