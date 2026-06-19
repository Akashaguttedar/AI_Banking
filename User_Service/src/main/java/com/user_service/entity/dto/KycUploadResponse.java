package com.user_service.entity.dto;

import java.util.UUID;

import com.user_service.enums.KycStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KycUploadResponse {
	private UUID        documentId;
    private String      documentType;
    private String      originalFileName;
    private String      fileSize;          // human readable e.g. "1.2 MB"
    private KycStatus   status;
    private String      statusMessage;
   

    // Overall KYC progress
    private KycProgressResponse kycProgress;
}
