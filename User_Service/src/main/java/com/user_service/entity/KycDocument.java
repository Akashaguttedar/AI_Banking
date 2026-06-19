package com.user_service.entity;

import java.util.UUID;

import com.user_service.enums.KycStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "kyc_documents")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KycDocument {

	
	@Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "document_id", updatable = false, nullable = false)
    private UUID documentId;

    // Link to customer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // PAN / AADHAR / PASSPORT / DRIVING_LICENSE / UTILITY_BILL
    @Column(name = "document_type", nullable = false, length = 50)
    private String documentType;

    // Original file name user uploaded
    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    // File stored as (renamed for security)
    @Column(name = "stored_file_name", nullable = false, length = 255)
    private String storedFileName;

    //S3 URL or local path
    @Column(name = "document_url", nullable = false, length = 500)
    private String documentUrl;

    //File size in bytes
    @Column(name = "file_size")
    private Long fileSize;

    //pdf/image/png/image/jpeg
    @Column(name = "content_type", length = 100)
    private String contentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private KycStatus status;

    @Column(name = "rejection_reason", length = 300)
    private String rejectionReason;
	
}
