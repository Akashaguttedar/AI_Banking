package com.user_service.entity.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KycProgressResponse {

    private int     totalUploaded;           // how many docs uploaded
    private int     totalRequired;           // minimum required (2 = PAN + AADHAR)
    private boolean mandatoryDocsComplete;   // true if PAN + AADHAR uploaded
    private String  customerStatus;          // PENDING_KYC / KYC_SUBMITTED

    // Which mandatory docs still missing
    private List<String> pendingDocuments;

    // Message to show user
    private String message;
}
