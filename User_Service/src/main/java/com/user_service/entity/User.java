package com.user_service.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.stereotype.Indexed;

import com.user_service.entity.listener.CustomerEntityListener;
import com.user_service.enums.CustomerStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "customer",indexes = {@Index(name = "idx_users_username",columnList = "username"),
		                             @Index(name="idx_users_email_hash",columnList = "email"),
                                       @Index(name="idx_users_pan_id",columnList = "pan_number")})
@Getter
@Setter	
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(CustomerEntityListener.class)
public class User extends BaseAuditEntity {

	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(nullable = false,updatable = false)
	private UUID cutomerId;
	
	@Column(unique = true,nullable = false)
	private String username;
	
	@Column(nullable = false,length = 100)
	private String first_name;
	
	@Column(nullable = false,length = 100)
	private String last_name;
	
	@Enumerated(EnumType.STRING)
	private CustomerStatus status;
	
	@Column(nullable = false,length = 255,unique = true)
	private String email;
	
	@Column(unique = true, nullable = false, length = 20)
	private String phone;
	
	@Column(nullable = false)
	private LocalDate datebirth;
	
	@Column(unique = true, nullable = false, length = 20)
	private String pan_number;
	
	@Column(unique = true, nullable = false, length = 12)
	private String adhar_number;
	
	@OneToOne(mappedBy = "user",cascade =CascadeType.ALL,fetch = FetchType.LAZY)
	private Address adresss;
	
	
	
}
