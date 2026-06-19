package com.user_service.mapper;

import com.user_service.entity.User;
import com.user_service.entity.dto.CustomerRegistrationRequest;

public class CustomerMapper {

	
	
	
	public static User toEntity(CustomerRegistrationRequest registrationRequest) {

		User user=new User();
		user.setUsername(registrationRequest.getUsername());
		user.setFirst_name(registrationRequest.getFirst_name());
		user.setLast_name(registrationRequest.getLast_name());
		user.setEmail(registrationRequest.getEmail());
		user.setPan_number(registrationRequest.getPan_number());
		user.setAdhar_number(registrationRequest.getAdhar_number());
		user.setPhone(registrationRequest.getPhone());
		user.setDatebirth(registrationRequest.getDatebirth());
		
		return user;
	}
}
