package com.user_service.entity;

import java.time.LocalDate;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;

@MappedSuperclass
@Data
public class BaseAuditEntity {

	
	@CreatedDate
	@Column(updatable = false)
	private LocalDate createdAt;
	
	@LastModifiedDate
	@Column(updatable = false)
	private LocalDate updatedAt;
	

     
	
	
}
