package com.user_service.controller;

import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
import com.user_service.payload.ApiResponse;
import com.user_service.services.CustomerServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

	
	private final CustomerServices customerServices;
	
	@PostMapping("/register")
	public ResponseEntity<ApiResponse<CustomerRegistrationResponse>> register(@Valid @RequestBody CustomerRegistrationRequest request){
		log.info("POST /api/v1/customers/register - received registration request for username={}", request != null ? request.getUsername() : "<null>");
		CustomerRegistrationResponse response = customerServices.registerCustomer(request);
		log.info("POST /api/v1/customers/register - registration successful for customerId={}", response != null ? response.getCutomerId() : "<null>");
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Customer registered successfully", response));
	}
	
	
	@DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponse<CustomerDeleteResponse>> delete(@PathVariable UUID customerId){
        log.info("DELETE /api/v1/customers/{} - delete request received", customerId);

         CustomerDeleteResponse delete = customerServices.delete(customerId);
        log.info("DELETE /api/v1/customers/{} - delete successful for username={}", customerId, delete != null ? delete.getUsername() : "<null>");
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Customer profile deleted successfully", delete));
    }
	
	@PutMapping("/{customerId}")
	public ResponseEntity<ApiResponse<CustomerUpdateResponse<Object>>> updateCustomerField(@PathVariable UUID customerId,@RequestBody CustomerUpdateReques updateReques){
		log.info("PUT /api/v1/customers/{} - update request received for field={}", customerId, updateReques != null ? "" : "<null>");
		CustomerUpdateResponse<Object> response = customerServices.updateCustomerField(customerId, updateReques);
		log.info("PUT /api/v1/customers/{} - update successful for field={}", customerId, updateReques != null ?  "": "<null>");
		return ResponseEntity.ok(ApiResponse.success("Customer profile update processed successfully", response));
	}
	
	@GetMapping("/{customerId}")
	public ResponseEntity<ApiResponse<CustomerResponse>> getCustomerById(
            @PathVariable UUID customerId) {

        log.info("[CONTROLLER] Get customer by ID " +
                 "customerId={}", customerId);

        CustomerResponse response =
        		customerServices.getCustomerById(customerId);

        return ResponseEntity.ok(
            ApiResponse.success("Customer fetched successfully", response));
    }
	

    @PostMapping(value="/{customerId}/kyc",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<KycUploadResponse>> uploadKyc(
            @PathVariable UUID           customerId,
            @RequestParam  String        documentType,
            @RequestParam  MultipartFile file) {

        log.info("[CONTROLLER] KYC upload request " +
                 "customerId={} documentType={} fileName={} size={}",
            customerId,
            documentType,
            file.getOriginalFilename(),
            file.getSize());

        KycUploadResponse response =
        		customerServices.uploadKycDocument(
                customerId, documentType, file);

        return ResponseEntity.ok(
            ApiResponse.success(
                "KYC document uploaded successfully", response));
    }
	
    @GetMapping("/kyc/pending")
	public ResponseEntity<ApiResponse<Page<KycReviewQueueItem>>> getPendingKyc(Pageable pageable){
    	return ResponseEntity.ok(
    		        ApiResponse.success("Pending KYC fetched successfully",customerServices.getPendingKycQueue(pageable)));
		
	}
	
    @GetMapping("/uploads/kyc/{customerId}/{uri}")
    public ResponseEntity<Resource> viewDocument(
            @PathVariable String customerId,
            @PathVariable String uri ) {

    	String urinew ="/api/v1/customers/uploads/kyc/".concat(customerId).concat("/"+uri);
    	
    	
       return customerServices.viewdocmnets(urinew);
    }
	
	
	
	
}