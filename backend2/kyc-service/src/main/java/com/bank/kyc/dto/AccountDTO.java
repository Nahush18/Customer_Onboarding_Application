package com.bank.kyc.dto;

public class AccountDTO {
    private String customerReferenceId;
    private String accountType;
    
	public String getCustomerReferenceId() {
		return customerReferenceId;
	}
	public void setCustomerReferenceId(String customerReferenceId) {
		this.customerReferenceId = customerReferenceId;
	}
	public String getAccountType() {
		return accountType;
	}
	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}
}

