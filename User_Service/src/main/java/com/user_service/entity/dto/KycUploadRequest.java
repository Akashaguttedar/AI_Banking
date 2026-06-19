package com.user_service.entity.dto;

import com.user_service.enums.KycDocumentType;
import com.user_service.validate.ValidEnum;

import jakarta.validation.constraints.NotBlank;

public class KycUploadRequest {
	    @NotBlank(message = "Document type is required")
	    @ValidEnum(
	        enumClass = KycDocumentType.class,
	        message   = "Invalid document type. Allowed: PAN, AADHAR, PASSPORT, DRIVING_LICENSE, UTILITY_BILL"
	    )
	    private String documentType;
}
