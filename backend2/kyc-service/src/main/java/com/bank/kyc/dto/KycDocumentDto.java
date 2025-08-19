package com.bank.kyc.dto;

import com.bank.kyc.entity.KycStatus;

public class KycDocumentDto {
    private String customerReferenceId;
    private String documentType;
    private String filePath;
    private boolean verified;
    private String fileName;
    private KycStatus status;
    
    
    
	public KycStatus getStatus() {
		return status;
	}
	public void setStatus(KycStatus kycStatus) {
		this.status = kycStatus;
	}
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	public String getCustomerReferenceId() {
		return customerReferenceId;
	}
	public void setCustomerReferenceId(String customerReferenceId) {
		this.customerReferenceId = customerReferenceId;
	}
	public String getDocumentType() {
		return documentType;
	}
	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}
	public String getFilePath() {
		return filePath;
	}
	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}
	public boolean isVerified() {
		return verified;
	}
	public void setVerified(boolean verified) {
		this.verified = verified;
	}

    
}

