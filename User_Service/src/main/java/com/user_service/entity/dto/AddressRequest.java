package com.user_service.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressRequest {
	
	@NotBlank
	@Size(min = 10, max = 500,
      message = "Address must be between 10 and 500 characters")
    private String address;
	
	@Size(min = 2, max = 100,
	          message = "City must be between 2 and 100 characters")
	@NotBlank
	private String city;
	
	@Size(min = 2, max = 100,
	          message = "State must be between 2 and 100 characters")
	@NotBlank
	private String state;
	
	@NotBlank
	@Pattern(regexp = "^[1-9][0-9]{5}$",
     message = "Invalid PIN code")
	@Size(min = 6, max = 6)
	private String pincode;
}
