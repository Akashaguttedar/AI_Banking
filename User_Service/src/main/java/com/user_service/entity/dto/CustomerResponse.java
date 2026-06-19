package com.user_service.entity.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.user_service.enums.CustomerStatus;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerResponse {

private UUID cutomerId;
	
	
	private String username;
		
	private String first_name;
		
	private String last_name;
	private String fullName;       // firstName + lastName combined
    private int    ageYears;       // calculated from dateOfBirth
	private CustomerStatus status;
	private String         statusDescription;
	private String email;
	
	private String phone;
	
	private String pan_number;
	
	private String adhar_number;
	
    private String address;
	
	
	private String city;
	
	
	private String state;
	
	
	private String pincode;
	
	
}
