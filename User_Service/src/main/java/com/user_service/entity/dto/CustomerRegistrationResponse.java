package com.user_service.entity.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.user_service.enums.CustomerStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRegistrationResponse {

	private UUID cutomerId;
	private CustomerStatus status;
	private LocalDate createdAt;
	
	
}
