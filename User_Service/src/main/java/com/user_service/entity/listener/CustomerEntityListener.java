package com.user_service.entity.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.user_service.entity.User;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CustomerEntityListener {

	
	
	private static ApplicationContext applicationContext;
	
	@Autowired
	public void setApplicationContext(ApplicationContext applicationContext) {
		CustomerEntityListener.applicationContext = applicationContext;
	}
	
	
	// Called BEFORE INSERT — normalize data
	@PrePersist
	public void prePersist(User user) {
		if (user.getEmail() != null) 
			user.setEmail(user.getEmail().toLowerCase().trim()); 
		if (user.getPan_number() != null) 
			user.setPan_number(user.getPan_number().toUpperCase().trim());
		if (user.getFirst_name() != null)
			user.setFirst_name(capitalize(user.getFirst_name())); 
		if (user.getLast_name() != null)
			user.setLast_name(capitalize(user.getLast_name()));
	}
	
	
	
	
	private String capitalize(String s) {
		return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
	}
	
	
	@PreUpdate
	public void preupdate(User user) {
		prePersist(user);
	}
	
	
}
