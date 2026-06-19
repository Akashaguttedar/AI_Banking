package com.user_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.user_service.entity.KycDocument;
import com.user_service.entity.dto.KycReviewQueueItem;
import com.user_service.enums.KycStatus;

@Repository
public interface KycDocumentRepository
        extends JpaRepository<KycDocument, UUID> {

    // All documents for a customer
   // List<KycDocument> findByUser_CutomerIdOrderByUploadedAtDesc(
    //    UUID customerId);

    // Count docs uploaded by customer
    long countByUser_cutomerId(UUID customerId);

    // Count verified docs
    long countByUser_cutomerIdAndStatus(
        UUID customerId, KycStatus status);

    // Check if specific doc type already uploaded
    boolean existsByUser_cutomerIdAndDocumentType(
        UUID customerId, String documentType);

    // Get specific doc type for customer
    Optional<KycDocument> findByUser_cutomerIdAndDocumentType(
        UUID customerId, String documentType);

    // Check if PAN + AADHAR both uploaded
    @Query("SELECT COUNT(k) FROM KycDocument k " +
           "WHERE k.user.cutomerId = :customerId " +
           "AND k.documentType IN ('PAN', 'AADHAR')")
    long countMandatoryDocuments(@Param("customerId") UUID customerId);
    
    //fetch listof doc of user
    List<KycDocument> findByUser_cutomerId(UUID userid);
    
    Optional<KycDocument> findByDocumentUrl(String uri);
    
    // Fallback lookup by stored file name (without path)
    Optional<KycDocument> findByStoredFileName(String storedFileName);
    
    
    Page<KycDocument> findByStatus(KycStatus kycStatus,Pageable pageable);
    
    
    
}