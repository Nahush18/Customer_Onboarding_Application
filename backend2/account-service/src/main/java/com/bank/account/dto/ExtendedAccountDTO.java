package com.bank.account.dto;

import com.bank.account.entity.AccountStatus;

public class ExtendedAccountDTO {
    private String accountType;
    private AccountStatus status;
    private Double balance; // add this

    public String getAccountType() {
        return accountType;
    }
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }
    public AccountStatus getStatus() {
        return status;
    }
    public void setStatus(AccountStatus status) {
        this.status = status;
    }
    public Double getBalance() {
        return balance;
    }
    public void setBalance(Double balance) {
        this.balance = balance;
    }
}


