package com.user_service.services.imp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.user_service.entity.Address;
import com.user_service.entity.KycDocument;
import com.user_service.entity.User;
import com.user_service.entity.dto.AddressRequest;
import com.user_service.entity.dto.CustomerDeleteResponse;
import com.user_service.entity.dto.CustomerRegistrationRequest;
import com.user_service.entity.dto.CustomerRegistrationResponse;
import com.user_service.entity.dto.CustomerResponse;
import com.user_service.entity.dto.CustomerUpdateReques;
import com.user_service.entity.dto.CustomerUpdateResponse;
import com.user_service.entity.dto.KycProgressResponse;
import com.user_service.entity.dto.KycReviewQueueItem;
import com.user_service.entity.dto.KycUploadResponse;
import com.user_service.enums.CustomerStatus;
import com.user_service.enums.KycDocumentType;
import com.user_service.enums.KycStatus;
import com.user_service.exception.BusinessException;
import com.user_service.exception.ResourceNotFoundException;
import com.user_service.mapper.CustomerMapper;
import com.user_service.mapper.CustomerMapperin;
import com.user_service.payload.FieldResult;
import com.user_service.repository.CustomerRepository;
import com.user_service.repository.KycDocumentRepository;
import com.user_service.services.CustomerServices;
import com.user_service.services.StorageService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerServicesIMP implements CustomerServices{


	private final CustomerRepository customerRepository;
	
	private final CustomerMapperin mapperin;

    private final KycDocumentRepository kycRepository;
   
    private final StorageService storageService;

    
 // Allowed file types
    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
        "application/pdf",
        "image/png",
        "image/jpeg",
        "image/jpg"
    );

    
    // Max file size 5 MB
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;


	@Override
	public CustomerRegistrationResponse registerCustomer(CustomerRegistrationRequest registrationRequest) {

		log.info("Entering registerCustomer for username={}", registrationRequest != null ? registrationRequest.getUsername() : "<null>");

		try {
			User user = mapperin.toentity(registrationRequest);
			user.setStatus(CustomerStatus.PENDING_KYC);
			user.setCreatedAt(LocalDate.now());
			user.setUpdatedAt(LocalDate.now());
			// log non-sensitive address fields
			if (registrationRequest != null && registrationRequest.getAddressRequest() != null) {
				log.debug("Address provided: city={}, state={}, pincode={}",
						registrationRequest.getAddressRequest().getCity(),
						registrationRequest.getAddressRequest().getState(),
						registrationRequest.getAddressRequest().getPincode());
			} else {
				log.debug("No address provided in registration request");
			}

			Address address=mapperin.toAddress(registrationRequest.getAddressRequest());
			address.setAdrressId(UUID.randomUUID());
			user.setAdresss(address);
			address.setUser(user);

			User save = customerRepository.save(user);
			log.info("Customer registered successfully: customerId={}, status={}", save.getCutomerId(), save.getStatus());

			return new CustomerRegistrationResponse(save.getCutomerId(),save.getStatus(),save.getCreatedAt());
		} catch (Exception ex) {
			log.error("Error registering customer username={}: {}", registrationRequest != null ? registrationRequest.getUsername() : "<null>", ex.getMessage(), ex);
			throw ex;
		}
	}



	@Override
	public CustomerDeleteResponse delete(UUID id) {
		
		log.info("Entering delete for customerId={}", id);
		try {
			User user=customerRepository.findById(id).orElseThrow(() -> {
				log.warn("Customer not found for id={}", id);
				return new ResourceNotFoundException("Customer not found");
			});
			
			long l =kycRepository.countByUser_cutomerId(id);
			
			if(l>0) {
				deletekycdocassociateduser(id);
			}

			customerRepository.delete(user);
			log.info("Customer deleted: customerId={}, username= {}", user.getCutomerId(), user.getUsername());

			return CustomerDeleteResponse.builder()
					.customerId(user.getCutomerId())
					.email(user.getEmail())
					.username(user.getUsername())
					.build();
		} catch (RuntimeException rex) {
			log.error("Delete failed for id={}: {}", id, rex.getMessage());
			throw rex;
		} catch (Exception ex) {
			log.error("Unexpected error deleting customer id={}: {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}


	private void deletekycdocassociateduser(UUID userid) {
		List<KycDocument> docid = kycRepository.findByUser_cutomerId(userid);
		
		
		for(KycDocument doc:docid) {
			storageService.delete(doc.getDocumentUrl());
		}
		
		kycRepository.deleteAll(docid);
	}
	
	
	
	
	@Transactional
	@Override
	public CustomerUpdateResponse<Object> updateCustomerField(UUID uuid, CustomerUpdateReques updateReques) {

		User user = customerRepository.findById(uuid).orElseThrow(() -> {
			log.warn("Customer not found for id={}", uuid);
			return new ResourceNotFoundException("Customer not found");
		});

		// ── STEP 1: Business validation ─────────────────────────────
		if (user.getStatus() == CustomerStatus.CLOSED) 
			throw new BusinessException("Cannot update a closed customer");

		if (user.getStatus() == CustomerStatus.SUSPENDED)
			throw new BusinessException("Account suspended. Contact support.");

		Map<String, FieldResult> updates = new HashMap<>();

		// ── STEP 2: Update all fields in a single consolidated method ─────
		updateAllFields(user, updateReques, updates);
		
		// ── STEP 3: Check if any updates were made ─────────────────────────
		boolean anyupdate = updates.entrySet().stream()
			.anyMatch(f -> "UPDATED".equals(f.getValue().getStatus()));
		
		boolean anynotupdate = updates.entrySet().stream()
			.anyMatch(f -> "SKIPPED".equals(f.getValue().getStatus()) || 
					"UNCHANGED".equals(f.getValue().getStatus()));

		// ── STEP 4: Save user if any updates were applied ───────────────────
		if (anyupdate) {
			customerRepository.save(user);
			log.info("[SERVICE] Customer updated customerId={} fields={}",
				user.getCutomerId(),
				updates.entrySet().stream()
					.filter(e -> "UPDATED".equals(e.getValue().getStatus()))
					.map(Map.Entry::getKey)
					.collect(Collectors.toList()));
		} else if (!anynotupdate) {
			log.info("[SERVICE] No updates applied customerId={}", user.getCutomerId());
			updates.put("Empty", FieldResult.builder()
				.reason("No updates applied for customerId: " + user.getCutomerId())
				.build());
		}

		return CustomerUpdateResponse.builder()
			.customerId(user.getCutomerId())
			.field(updates)
			.build();
	}

	/**
	 * Consolidated method to update all customer fields at once
	 * Handles: First Name, Last Name, Phone, Address, City, State, Pincode
	 * Each field is validated and updated only if necessary
	 */
	private void updateAllFields(User user, CustomerUpdateReques updateReques, Map<String, FieldResult> updates) {
		
		// Update First Name
		updateStringField(user.getFirst_name(), updateReques.getFirstName(), "First Name",
			newValue -> {
				log.info("[SERVICE] Updating firstName from={} to={} customerId={}",
					user.getFirst_name(), newValue, user.getCutomerId());
				user.setFirst_name(newValue);
			}, updates);

		// Update Last Name
		updateStringField(user.getLast_name(), updateReques.getLastName(), "Last Name",
			newValue -> {
				log.info("[SERVICE] Updating lastName from={} to={} customerId={}",
					user.getLast_name(), newValue, user.getCutomerId());
				user.setLast_name(newValue);
			}, updates);

		// Update Phone
		updateStringField(user.getPhone(), updateReques.getPhone(), "Phone Number",
			newValue -> {
				log.info("[SERVICE] Updating phone from={} to={} customerId={}",
					user.getPhone(), newValue, user.getCutomerId());
				user.setPhone(newValue);
			}, updates);

		// Update Address fields if address object exists
		if (user.getAdresss() != null) {
			updateStringField(user.getAdresss().getAddress(), updateReques.getAddress(), "Address",
				newValue -> {
					log.info("[SERVICE] Updating address from={} to={} customerId={}",
						user.getAdresss().getAddress(), newValue, user.getCutomerId());
					user.getAdresss().setAddress(newValue);
				}, updates);

			// Update City
			updateStringField(user.getAdresss().getCity(), updateReques.getCity(), "City",
				newValue -> {
					log.info("[SERVICE] Updating city from={} to={} customerId={}",
						user.getAdresss().getCity(), newValue, user.getCutomerId());
					user.getAdresss().setCity(newValue);
				}, updates);

			// Update State
			updateStringField(user.getAdresss().getState(), updateReques.getState(), "State",
				newValue -> {
					log.info("[SERVICE] Updating state from={} to={} customerId={}",
						user.getAdresss().getState(), newValue, user.getCutomerId());
					user.getAdresss().setState(newValue);
				}, updates);

			// Update Pincode
			updateStringField(user.getAdresss().getPincode(), updateReques.getPinCode(), "Pincode",
				newValue -> {
					log.info("[SERVICE] Updating pincode from={} to={} customerId={}",
						user.getAdresss().getPincode(), newValue, user.getCutomerId());
					user.getAdresss().setPincode(newValue);
				}, updates);
		}
	}

	/**
	 * Generic helper method to update a string field with validation
	 * Handles: null check, blank check, unchanged value check, and actual update
	 * 
	 * @param currentValue The current value of the field
	 * @param newValue The new value provided in the request
	 * @param fieldName The name of the field (for logging and response)
	 * @param updateAction The action to perform if the value needs to be updated
	 * @param updates The map to store update results
	 */
	private void updateStringField(String currentValue, String newValue, String fieldName,
			Consumer<String> updateAction, Map<String, FieldResult> updates) {
		
		// Skip if new value is null
		if (newValue == null) {
			return;
		}

		// Skip if new value is blank
		if (newValue.isBlank()) {
			updates.put(fieldName, FieldResult.builder()
				.status("SKIPPED")
				.reason("Value was blank or null")
				.build());
			return;
		}

		// Skip if value hasn't changed
		if (currentValue != null && currentValue.equalsIgnoreCase(newValue)) {
			updates.put(fieldName, FieldResult.builder()
				.status("UNCHANGED")
				.reason("Value matches existing value")
				.build());
			return;
		}

		// Update the field
		updateAction.accept(newValue);
		updates.put(fieldName, FieldResult.builder()
			.status("UPDATED")
			.value(newValue)
			.build());
	}


	@Transactional(readOnly = true)
	@Override
	public CustomerResponse getCustomerById(UUID uuid) {
		// ── STEP 1: Fetch from DB ──────────────────────────────
        User user = customerRepository
            .findById(uuid)
            .orElseThrow(() -> {
                log.warn("[SERVICE] Customer not found " +
                         "customerId={} correlationId={}",
                         uuid);
                return new ResourceNotFoundException(
                    "Customer not found with id: " + uuid);
            });

        // ── STEP 2: Check if closed ────────────────────────────
        // Closed customers should not be accessible
        if (user.getStatus() == CustomerStatus.CLOSED) {
            log.warn("[SERVICE] Attempt to access closed account " +
                     "customerId={} correlationId={}",
                user.getCutomerId());
            throw new BusinessException(
                "This customer account has been closed");
        }
        log.info("[SERVICE] Customer fetched successfully " +
                "customerId={} status={} correlationId={}",
                user.getCutomerId(), user.getStatus());
        
        CustomerResponse toresponseaddress = mapperin.toresponseaddress(user.getAdresss());
        CustomerResponse toresponse = mapperin.toresponse(user);
           toresponse.setAddress(toresponseaddress.getAddress());
           toresponse.setCity(toresponseaddress.getCity());
           toresponse.setState(toresponseaddress.getState());
           toresponse.setPincode(toresponseaddress.getPincode());
        
		return toresponse;
	}



	@Override
	public KycUploadResponse uploadKycDocument(UUID userid, String documentType, MultipartFile file) {
		
		
		
		 log.info("[SERVICE] KYC upload started customerId={} " +
                 "documentType={}",
            userid, documentType);
		
		 // ── STEP 1: Validate customer exists ───────────────────
		User user= customerRepository.findById(userid).orElseThrow(
				 ()-> new ResourceNotFoundException(
				 "Customer not found with id: " + userid));
		 
		 // ── STEP 2: Check customer status ──────────────────────
	     // Only PENDING_KYC and KYC_SUBMITTED can upload
		
		if(user.getStatus()==CustomerStatus.ACTIVE) {
			 throw new BusinessException(
		                "KYC already verified. No further uploads required.");
		}
		
		if(user.getStatus()==CustomerStatus.SUSPENDED
				|| user.getStatus()==CustomerStatus.CLOSED) {
			  throw new BusinessException(
		                "Cannot upload KYC for " +
		                user.getStatus().name() + " account.");
		}
		// ── STEP 3: Validate document type ─────────────────────
		KycDocumentType docType = null;
		try {
			docType=docType.valueOf(documentType.toUpperCase());
			
		}catch (IllegalArgumentException  e) {
			 throw new BusinessException(
		                "Invalid document type: " + documentType +
		                ". Allowed: PAN, AADHAR, PASSPORT, DRIVING_LICENSE, UTILITY_BILL");
		}
		
		 // ── STEP 4: Validate file is not empty ─────────────────
		
		if(file==null || file.isEmpty()) {
			throw new BusinessException("File cannot be empty");
		}
		
		 // ── STEP 5: Validate file type ─────────────────────────
	    String contentType= file.getContentType();
	    
		if(contentType== null ||
				!ALLOWED_CONTENT_TYPES.contains(contentType)) {
			throw new BusinessException(
	                "Invalid file type: " + contentType +
	                ". Allowed: PDF, PNG, JPG, JPEG");
		}
		
		  // ── STEP 6: Validate file size ─────────────────────────
		if(file.getSize()>MAX_FILE_SIZE) {
			throw new BusinessException(
	                "File size " + formatFileSize(file.getSize()) +
	                " exceeds maximum allowed size of 5 MB");
		}
		
		// ── STEP 7: Check if document type already uploaded ────
        // If already uploaded → replace it (re-upload case)
		
		boolean isReUpload = kycRepository
				.existsByUser_cutomerIdAndDocumentType(
						userid, docType.name());
			
		
		if(isReUpload) {
			 log.info("[SERVICE] Re-uploading existing document " +
                     "type={} customerId={}",
                docType, userid);
			 
			 // Get old document and delete file from storage
			 
			 kycRepository.findByUser_cutomerIdAndDocumentType(
					 userid, docType.name())
			 .ifPresent(olddoc-> {
				 storageService.delete(olddoc.getDocumentUrl());
				 kycRepository.delete(olddoc);
				 log.info("[SERVICE] Old document deleted type={}",
	                        olddoc.getContentType());

			 });
	
		}
		
		
		 // ── STEP 8: Generate unique file name ──────────────────
		    String originalFileName = file.getOriginalFilename();
	        String extension        = getExtension(originalFileName);
	        String storedFileName   = userid + "_" +
	                                  docType.name() + "_" +
	                                  UUID.randomUUID() + "." + extension;
		
	     // Store under: kyc/{customerId}/{storedFileName}
	       String storagePath = userid + "/" + storedFileName;
	       
	       // ── STEP 9: Upload file to storage ─────────────────────
	        String fileUrl = storageService.upload(file, storagePath);
	        
	        log.info("[SERVICE] File uploaded to storage path={}",
	                fileUrl);
	        
	        // ── STEP 10: Save KycDocument record to DB ─────────────
	        
	        KycDocument kycDocument = KycDocument.builder()
	                .user(user)
	                .documentType(docType.name())
	                .originalFileName(originalFileName)
	                .storedFileName(storedFileName)
	                .documentUrl(fileUrl)
	                .fileSize(file.getSize())
	                .contentType(contentType)
	                .status(KycStatus.PENDING_VERIFICATION)
	                .build();
	        
	        KycDocument saved =  kycRepository.save(kycDocument);
	        
	        log.info("[SERVICE] KYC document saved " +
	                 "documentId={} type={} customerId={}",
	            saved.getDocumentId(), docType, userid);
	        
	     // ── STEP 11: Check mandatory documents ─────────────────
	        // PAN + AADHAR both uploaded → update customer to KYC_SUBMITTED
	      
	        long mandatoryCount  = kycRepository.countMandatoryDocuments(userid);
	        
	        if (mandatoryCount >= 2 &&
	                user.getStatus() == CustomerStatus.PENDING_KYC) {
	            user.setStatus(CustomerStatus.KYC_SUBMITTED);
	            customerRepository.save(user);

	            log.info("[SERVICE] Customer status updated to KYC_SUBMITTED " +
	                     "customerId={}", userid);
	        }

	        
	     // ── STEP 12: Build progress info ───────────────────────
	        KycProgressResponse progress =
	            buildKycProgress(userid, user);
	        
	        
	        log.info("[SERVICE] KYC upload complete " +
	                 "documentId={} customerId={}",
	            saved.getDocumentId(), userid);
	        
	        // ── STEP 13: Build and return response ─────────────────
	        return KycUploadResponse.builder()
	                .documentId(saved.getDocumentId())
	                .documentType(docType.getDisplayName())
	                .originalFileName(originalFileName)
	                .fileSize(formatFileSize(file.getSize()))
	                .status(KycStatus.PENDING_VERIFICATION)
	                .statusMessage("Document uploaded successfully. " +
	                               "Verification will be completed within 24-48 hours.")
	                .kycProgress(progress)
	                .build();
	}
	
	
	
	// ── Helper: Build KYC progress response ────────────────────
    private KycProgressResponse buildKycProgress(UUID     customerId,
                                                  User customer) {
        long mandatory    = kycRepository
            .countMandatoryDocuments(customerId);
        long totalUploaded = kycRepository
            .countByUser_cutomerId(customerId);

        boolean mandatoryComplete = mandatory >= 2;

        // Which mandatory docs are still missing
        List<String> pending = new ArrayList<>();
        
        if (!kycRepository
                .existsByUser_cutomerIdAndDocumentType(
                    customerId, "PAN")) {
            pending.add("PAN Card");
        }
        if (!kycRepository
                .existsByUser_cutomerIdAndDocumentType(
                    customerId, "AADHAR")) {
            pending.add("Aadhar Card");
        }

        String message;
        
        if (!mandatoryComplete) {
            message = "Please upload: " + String.join(", ", pending);
        } else if (customer.getStatus() == CustomerStatus.KYC_SUBMITTED) {
            message = "All mandatory documents uploaded. " +
                      "Awaiting verification.";
        } else {
            message = "KYC complete.";
        }

        return KycProgressResponse.builder()
            .totalUploaded((int) totalUploaded)
            .totalRequired(KycDocumentType.MANDATORY.size())  // 2
            .mandatoryDocsComplete(mandatoryComplete)
            .customerStatus(customer.getStatus().name())
            .pendingDocuments(pending)
            .message(message)
            .build();
    }
	
	 // ── Helper: Format file size ────────────────────────────────
    private String formatFileSize(long bytes) {
        if (bytes < 1024)
            return bytes + " B";
        if (bytes < 1024 * 1024)
            return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024));
    }
    
    // ── Helper: Get file extension ──────────────────────────────
    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains("."))
            return "bin";
        return fileName.substring(fileName.lastIndexOf(".") + 1)
                       .toLowerCase();
    }



	@Override
	public KycProgressResponse verifyKycDocument(UUID userid) {
		 log.info("[SERVICE] KYC upload started customerId={} ",userid);
		
		// ── STEP 1: Validate customer exists ───────────────────
		User user= customerRepository.findById(userid).orElseThrow(
				 ()-> new ResourceNotFoundException(
				"Customer not found with id: " + userid));
		 
		 
		 return null;
	}



	@Override
	@Transactional(readOnly = true)
	public Page<KycReviewQueueItem> getPendingKycQueue(Pageable pageable) {
		
		
		Page<KycDocument> pendingDocs = kycRepository.findByStatus(KycStatus.PENDING_VERIFICATION, pageable);
		
		return pendingDocs.map(doc -> KycReviewQueueItem.builder()
				.customerId(doc.getUser().getCutomerId())
				.documentId(doc.getDocumentId())
				.customerName(doc.getUser().getFirst_name()+" "+doc.getUser().getLast_name())
				.documentType(doc.getContentType())
				.originalFileName(doc.getOriginalFileName())
				.documentUrl(doc.getDocumentUrl())
				.build());
				
				
	}



	@Override
	public ResponseEntity<Resource> viewdocmnets(String uri) {
		log.info("[SERVICE] viewdocmnets called with uri={}", uri);

		// Try direct lookup by stored documentUrl
		KycDocument document = kycRepository.findByDocumentUrl(uri).orElse(null);

		// Fallback: try lookup by stored file name (filename only)
		if (document == null) {
			try {
				String maybeFileName = uri == null ? null : java.nio.file.Paths.get(uri).getFileName().toString();
				if (maybeFileName != null) {
					document = kycRepository.findByStoredFileName(maybeFileName).orElse(null);
					if (document != null) {
						log.info("[SERVICE] viewdocmnets fallback matched document by storedFileName={}", maybeFileName);
					}
				}
			} catch (Exception ex) {
				log.warn("[SERVICE] viewdocmnets fallback filename extraction failed for uri={} error={}", uri, ex.getMessage());
			}
		}

		if (document == null) {
			log.error("[SERVICE] Document not found for uri={}", uri);
			throw new ResourceNotFoundException("Document not found for uri: " + uri);
		}

		// Use storage service to load the underlying resource
		Resource view = storageService.view(document.getDocumentUrl());

		// Ensure content type exists
		String contentType = document.getContentType();
		if (contentType == null || contentType.isBlank()) {
			contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
		}

		return ResponseEntity
				.ok()
				.contentType(MediaType.parseMediaType(contentType))
				.body(view);
	}

}