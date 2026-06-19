package com.user_service.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.user_service.entity.User;


public interface CustomerRepository extends JpaRepository<User, UUID> {

	
	boolean existsByUsername(String username);
	
}
