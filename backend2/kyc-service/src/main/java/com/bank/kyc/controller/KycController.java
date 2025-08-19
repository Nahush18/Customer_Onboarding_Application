package com.bank.kyc.controller;

import com.bank.kyc.service.KycService;
import com.bank.kyc.service.KycServiceImpl;
import com.bank.kyc.dto.KycDocumentDto;
import com.bank.kyc.entity.KycDocument;
import com.bank.kyc.entity.KycStatus;
import com.bank.kyc.repository.KycDocumentRepository;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kyc")
@Tag(name = "KYC API", description = "Endpoints for KYC document upload, verification, and management")
public class KycController {

    private final KycService kycService;
    
    @Autowired
    private KycDocumentRepository kycRepo;
    
    

    private final KycServiceImpl kycServiceImpl;
    public KycController(KycService kycService, KycServiceImpl kycServiceImpl) {
        this.kycService = kycService;
        this.kycServiceImpl = kycServiceImpl;
    }
    
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Customer uploads Aadhaar, PAN, and Photo for KYC")
    public ResponseEntity<?> uploadKycDocuments(
    	@Parameter(description = "Customer Reference ID", required = true)
        @RequestParam("customerReferenceId") String customerRef,
        @Parameter(
                description = "Aadhaar file", 
                required = true,
                content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)
            )
        @RequestParam("aadhaar") MultipartFile aadhaar,
        @Parameter(
                description = "PAN file", 
                required = true,
                content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)
            )
        @RequestParam("pan") MultipartFile pan,
        @Parameter(
                description = "Photo file", 
                required = true,
                content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)
            )
        @RequestParam("photo") MultipartFile photo) {

        Map<String, MultipartFile> files = Map.of(
            "AADHAAR", aadhaar,
            "PAN", pan,
            "PHOTO", photo
        );

        kycService.uploadDocuments(customerRef, files);
        return ResponseEntity.ok("KYC documents uploaded successfully");
    }





    @GetMapping("/{customerId}")
    @Operation(summary = "Retrieve uploaded KYC documents")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<KycDocumentDto>> getKycDetails(@PathVariable String customerId) {
        List<KycDocumentDto> docs = kycService.getKycDocuments(customerId);
        return ResponseEntity.ok(docs);
    }

    @DeleteMapping("/{customerId}")
    @Operation(summary = "Admin deletes all KYC documents for customer")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteKyc(@PathVariable String customerId) {
        kycService.deleteKycDocuments(customerId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/download/{customerRef}/{docType}")
    @Operation(summary = "Download actual document by referenceId and type")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<byte[]> downloadByCustomerRefAndType(@PathVariable String customerRef,
                                                               @PathVariable String docType) {
        KycDocument doc = kycRepo.findByCustomerReferenceIdAndDocumentType(customerRef, docType)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));

        Path filePath = Paths.get(doc.getFilePath());
        try {
            byte[] fileContent = Files.readAllBytes(filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentDisposition(ContentDisposition.builder("attachment")
                .filename(doc.getFileName())
                .build());
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read file");
        }
    }
    
    @PutMapping("/verify/{customerRef}/{docType}")
    @Operation(summary = "Verifiy the KYC document uploaded by customer")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<String> verifyKycDoc(@PathVariable String customerRef,
                                               @PathVariable String docType) {
        KycDocument doc = kycRepo.findByCustomerReferenceIdAndDocumentType(customerRef, docType)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
        
        doc.setVerified(true); 
        doc.setStatus(KycStatus.VERIFIED);
        doc.setRejectionReason(null);
        kycRepo.save(doc);

        kycServiceImpl.verifyDocument(doc.getId()); // 👈 Call this to check if all 3 docs are verified

        return ResponseEntity.ok("KYC document verified");
    }


    
    @PutMapping("/reject/{customerRef}/{docType}")
    @Operation(summary = "Reject KYC document uploaded by customer")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<String> rejectKycDoc(@PathVariable String customerRef,
                                               @PathVariable String docType,
                                               @RequestParam String reason) {
        KycDocument doc = kycRepo.findByCustomerReferenceIdAndDocumentType(customerRef, docType)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
        
        doc.setVerified(true);
        doc.setStatus(KycStatus.REJECTED);
        doc.setRejectionReason(reason); // ✅ dynamic reason set here
        kycRepo.save(doc);

//        kycServiceImpl.notifyKycStatus(customerRef); // ✅ this sends the rejection email
        
        kycServiceImpl.checkAndNotifyIfAllDocumentsProcessed(customerRef);


        return ResponseEntity.ok("KYC document rejected with reason: " + reason);
    }

    
    @GetMapping("/view/{customerRef}/{docType}")
    @Operation(summary = "Preview the uploaded KYC document of customer")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<byte[]> viewDocument(@PathVariable String customerRef,
                                               @PathVariable String docType) {
        KycDocument doc = kycRepo.findByCustomerReferenceIdAndDocumentType(customerRef, docType)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
        Path path = Paths.get(doc.getFilePath());
        try {
            byte[] content = Files.readAllBytes(path);
            String contentType;
            if (doc.getFileName().toLowerCase().endsWith(".pdf")) {
                contentType = "application/pdf"; // :white_check_mark: Force correct PDF MIME
            } else {
                contentType = Files.probeContentType(path);
                if (contentType == null) contentType = "application/octet-stream";
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentDisposition(ContentDisposition.inline().filename(doc.getFileName()).build()); // :white_check_mark: Inline for display
            return new ResponseEntity<>(content, headers, HttpStatus.OK);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read file");
        }
    }


}
