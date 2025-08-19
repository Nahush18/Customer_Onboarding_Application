package com.bank.kyc.service;
import com.bank.kyc.dto.AccountDTO; // use this DTO


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import com.bank.kyc.dto.AccountDTO;
import com.bank.kyc.dto.KycDocumentDto;
import com.bank.kyc.entity.Customer;
import com.bank.kyc.entity.KycDocument;
import com.bank.kyc.entity.KycStatus;
import com.bank.kyc.repository.CustomerRepository;
import com.bank.kyc.repository.KycDocumentRepository;
import com.bank.kyc.repository.UserLoginRepository;
import jakarta.transaction.Transactional;

@Service
public class KycServiceImpl implements KycService {

    @Autowired
    private KycDocumentRepository kycRepo;

    private final String uploadDir = "uploads";
    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private EmailSenderService emailSender;

    @Autowired
    private EmailTemplateBuilder emailBuilder;

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private UserLoginRepository userLoginRepo;
    
    @Autowired
    private KycDocumentRepository documentRepo;
    
    @Override
    public void uploadDocuments(String customerReferenceId, Map<String, MultipartFile> files) {
        Path customerDir = Paths.get(uploadDir, customerReferenceId);

        try {
            Files.createDirectories(customerDir);

            for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                String documentType = entry.getKey(); // e.g., PAN / AADHAAR / PHOTO
                MultipartFile file = entry.getValue();
                
                Optional<KycDocument> existingOpt =
                        kycRepo.findByCustomerReferenceIdAndDocumentType(customerReferenceId, documentType);

                    if (existingOpt.isPresent() && existingOpt.get().getStatus() == KycStatus.VERIFIED) {
                        continue;
                    }

                 existingOpt.ifPresent(kycRepo::delete);

                if (!file.isEmpty()) {
                    String originalFilename = file.getOriginalFilename();
                    String uniqueFileName = UUID.randomUUID() + "_" + originalFilename;
                    Path filePath = customerDir.resolve(uniqueFileName);

                    // Store file on disk
                    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                    // Convert file to Base64
                    byte[] fileBytes = file.getBytes();
                    String base64Encoded = Base64.getEncoder().encodeToString(fileBytes);

                    // Create and save KycDocument entity
                    KycDocument doc = new KycDocument();
                    doc.setCustomerReferenceId(customerReferenceId);
                    doc.setDocumentType(documentType);
                    doc.setFilePath(filePath.toString());
                    doc.setFileName(originalFilename);
                    doc.setBase64Data(base64Encoded); // assuming you've added this field to the entity
                    doc.setVerified(false);
                    doc.setStatus(KycStatus.PENDING); // ✅ Default status
                    doc.setRejectionReason(null); // ✅ Reset rejection reason
                    
                    kycRepo.save(doc);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to store KYC files for customerId: " + customerReferenceId, e);
        }
    }
    
    private String extractAccountNumber(String response) {
        if (response != null && response.contains(":")) {
            return response.split(":")[1].trim();
        }
        return "UNKNOWN";
    }

   
    private void createAccountAfterKyc(String customerRefId, String email, String fullName) {
        String url = "http://localhost:8083/api/accounts/create";

        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setCustomerReferenceId(customerRefId);
        accountDTO.setAccountType("SAVINGS"); // or dynamically fetched

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AccountDTO> request = new HttpEntity<>(accountDTO, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            String responseBody = response.getBody();

            // ✅ Extract account number and send email
            String accountNumber = extractAccountNumber(responseBody);
            String emailBody = emailBuilder.buildAccountCreated(fullName, accountNumber, "SAVINGS");
            emailSender.sendEmail(email, "Account Created 🎉", emailBody);

            System.out.println("✅ Account creation success: " + responseBody);
        } catch (Exception e) {
            System.err.println("❌ Account creation failed: " + e.getMessage());
        }
    }



    
    public ResponseEntity<String> verifyDocument(Long docId) {
        KycDocument doc = documentRepo.findById(docId)
            .orElseThrow(() -> new RuntimeException("Document not found"));

        doc.setVerified(true);
        doc.setStatus(KycStatus.VERIFIED);
        documentRepo.save(doc);

        String customerId = doc.getCustomerReferenceId();
        long verifiedDocs = documentRepo.countByCustomerReferenceIdAndStatusVerified(customerId);

        if (verifiedDocs >= 3) {
            Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
            customer.setKycStatus("VERIFIED");
            customerRepo.save(customer);

            // ✅ Send KYC success email
            String body = emailBuilder.buildKycSuccessMail(customer.getFullName(), customerId);
            emailSender.sendEmail(customer.getEmail(), "KYC Verification Successful", body);

            // ✅ Create bank account
            createAccountAfterKyc(customerId, customer.getEmail(), customer.getFullName());
        }

        return ResponseEntity.ok("Document verified successfully");
    }




    @Override
    public List<KycDocumentDto> getKycDocuments(String customerReferenceId) {
        return kycRepo.findByCustomerReferenceId(customerReferenceId)
            .stream()
            .map(doc -> {
                KycDocumentDto dto = new KycDocumentDto();
                dto.setCustomerReferenceId(doc.getCustomerReferenceId());
                dto.setDocumentType(doc.getDocumentType());
                dto.setFilePath(doc.getFilePath());
                dto.setFileName(doc.getFileName());
                dto.setVerified(doc.isVerified());
                dto.setStatus(doc.getStatus());
                return dto;
            })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteKycDocuments(String customerReferenceId) {
        List<KycDocument> docs = kycRepo.findByCustomerReferenceId(customerReferenceId);
        docs.forEach(doc -> {
            try {
                Files.deleteIfExists(Paths.get(doc.getFilePath()));
            } catch (IOException e) {
                // Log or handle if needed
            }
        });
        kycRepo.deleteByCustomerReferenceId(customerReferenceId);
    }
    
    public void notifyKycStatus(String customerRef) {
        List<KycDocument> docs = kycRepo.findByCustomerReferenceId(customerRef);

        List<String> verified = new ArrayList<>();
        List<String> rejected = new ArrayList<>();
        Map<String, String> reasons = new HashMap();

        for (KycDocument doc : docs) {
            if (doc.getStatus() == KycStatus.VERIFIED) {
                verified.add(doc.getDocumentType());
            } else if (doc.getStatus() == KycStatus.REJECTED) {
                rejected.add(doc.getDocumentType());
                reasons.put(doc.getDocumentType(), doc.getRejectionReason());
            }
        }

        if (!verified.isEmpty() || !rejected.isEmpty()) {
            String email = userLoginRepo.findByCustomerReferenceId(customerRef).orElseThrow().getEmail();
            String name = customerRepo.findById(customerRef).map(Customer::getFullName).orElse("Customer");
            String body = emailBuilder.buildKycNotification(name, verified, rejected, reasons);
            emailSender.sendEmail(email, "KYC Update for UNS Bank", body);
        }
    }

    public void checkAndNotifyIfAllDocumentsProcessed(String customerRef) {
        List<KycDocument> docs = kycRepo.findByCustomerReferenceId(customerRef);

        if (docs.size() < 3) return; // Not all uploaded yet

        boolean allProcessed = docs.stream()
            .allMatch(doc -> doc.getStatus() == KycStatus.VERIFIED || doc.getStatus() == KycStatus.REJECTED);

        if (allProcessed) {
            notifyKycStatus(customerRef); // ✅ Send consolidated email
        }
    }

}
