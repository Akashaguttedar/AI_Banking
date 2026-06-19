package com.user_service.entity.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KycReviewQueueItem {
	
	private UUID documentId;
    private UUID customerId;
    private String customerName;      // so admin doesn't have to look it up separately
    private String documentType;
    private String originalFileName;
    private String documentUrl;       // admin clicks this to view/download the file
   
}
