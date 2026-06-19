package com.user_service.enums;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
public enum KycDocumentType {

	PAN            ("PAN Card",          true,  1),
    AADHAR         ("Aadhar Card",       true,  1),
    PASSPORT       ("Passport",          false, 1),
    DRIVING_LICENSE("Driving License",   false, 1),
    UTILITY_BILL   ("Utility Bill",      false, 1);

    private final String displayName;
    private final boolean required;      // PAN + AADHAR are mandatory
    private final int maxAllowed;        // max uploads per document type

    KycDocumentType(String displayName,
                    boolean required,
                    int maxAllowed) {
        this.displayName = displayName;
        this.required    = required;
        this.maxAllowed  = maxAllowed;
    }

    // Mandatory documents required for KYC approval
    public static final List<KycDocumentType> MANDATORY =
        List.of(PAN, AADHAR);
	
}
