package com.user_service.services;

import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.user_service.entity.dto.CustomerDeleteResponse;
import com.user_service.entity.dto.CustomerRegistrationRequest;
import com.user_service.entity.dto.CustomerRegistrationResponse;
import com.user_service.entity.dto.CustomerResponse;
import com.user_service.entity.dto.CustomerUpdateReques;
import com.user_service.entity.dto.CustomerUpdateResponse;
import com.user_service.entity.dto.KycProgressResponse;
import com.user_service.entity.dto.KycReviewQueueItem;
import com.user_service.entity.dto.KycUploadResponse;

public interface CustomerServices {

	public CustomerRegistrationResponse  registerCustomer(CustomerRegistrationRequest registrationRequest);
	public CustomerDeleteResponse  delete(UUID id); 
	
	public CustomerUpdateResponse<Object> updateCustomerField(UUID uuid,CustomerUpdateReques updateReques);
	
	public CustomerResponse getCustomerById(UUID uuid);
	
	public KycUploadResponse uploadKycDocument(
	        UUID           customerId,
	        String         documentType,
	        MultipartFile  file
	    );
	
	public KycProgressResponse verifyKycDocument(UUID uuid);
	
	public Page<KycReviewQueueItem> getPendingKycQueue(Pageable pageable);
	
	public ResponseEntity<Resource> viewdocmnets(String uri);
	
	
}
