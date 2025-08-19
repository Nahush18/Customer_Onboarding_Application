package com.bank.kyc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bank.kyc.entity.KycDocument;

import jakarta.transaction.Transactional;

@Repository
public interface KycDocumentRepository extends JpaRepository<KycDocument, Long> {
    List<KycDocument> findByCustomerReferenceId(String customerReferenceId);
    @Modifying
    @Transactional
    @Query("DELETE FROM KycDocument k WHERE k.customerReferenceId = :customerReferenceId")
    void deleteByCustomerReferenceId(@Param("customerReferenceId") String customerReferenceId);
    Optional<KycDocument> findByCustomerReferenceIdAndDocumentType(String customerReferenceId, String documentType);
    long countByCustomerReferenceIdAndVerifiedTrue(String customerReferenceId);
    @Query("SELECT COUNT(k) FROM KycDocument k WHERE k.customerReferenceId = :customerReferenceId AND k.status = 'VERIFIED'")
    long countByCustomerReferenceIdAndStatusVerified(@Param("customerReferenceId") String customerReferenceId);

}

