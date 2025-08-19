package com.bank.account.service;

import java.util.List;

import com.bank.account.dto.AccountDTO;
import com.bank.account.dto.ExtendedAccountDTO;
import com.bank.account.entity.BankAccount;

public interface AccountService {
    String createAccount(AccountDTO accountDTO);
    BankAccount getAccountByCustomerRef(String customerRef);
    void updateAccount(String accountNumber, ExtendedAccountDTO dto); // updated signature
    void deleteAccount(String accountNumber); // updated signature
	List<BankAccount> getAllAccounts();
}

