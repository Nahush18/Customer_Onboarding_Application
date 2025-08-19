package com.bank.kyc.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.bank.kyc.dto.KycDocumentDto;

public interface KycService {
    void uploadDocuments(String customerReferenceId, Map<String, MultipartFile> files);

    List<KycDocumentDto> getKycDocuments(String customerReferenceId);

    void deleteKycDocuments(String customerReferenceId);
}
