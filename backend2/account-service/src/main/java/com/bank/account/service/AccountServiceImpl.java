package com.bank.account.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.bank.account.dto.AccountDTO;
import com.bank.account.dto.ExtendedAccountDTO;
import com.bank.account.entity.AccountStatus;
import com.bank.account.entity.BankAccount;
import com.bank.account.entity.Customer;
import com.bank.account.repository.BankAccountRepository;
import com.bank.account.repository.CustomerRepository;
import com.bank.account.repository.UserLoginRepository;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private BankAccountRepository accountRepo;
    
    @Autowired
    private EmailSenderService emailSender;
    
    @Autowired
    private UserLoginRepository userLoginRepo;
    
    @Autowired
    private CustomerRepository customerRepo;
    
    @Autowired
    private EmailTemplateBuilder emailBuilder;
    
    @Override
    public String createAccount(AccountDTO accountDTO) {
        BankAccount account = new BankAccount();
        account.setCustomerReferenceId(accountDTO.getCustomerReferenceId());
        account.setAccountType(accountDTO.getAccountType());
        account.setAccountNumber(generateAccountNumber());
        account.setStatus(AccountStatus.ACTIVE);
        account.setCreatedAt(LocalDateTime.now());

        accountRepo.save(account);
        // Get customer email
        String customerEmail = userLoginRepo.findByCustomerReferenceId(account.getCustomerReferenceId())
            .orElseThrow().getEmail();

        // Get name (optional)
        String name = customerRepo.findById(account.getCustomerReferenceId())
            .map(Customer::getFullName).orElse("Customer");

        String message = emailBuilder.buildAccountCreated(name, account.getAccountNumber(), account.getAccountType());
        emailSender.sendEmail(customerEmail, "Account Created 🎉", message);
        return account.getAccountNumber();
    }

    @Override
    public BankAccount getAccountByCustomerRef(String customerRef) {
        return accountRepo.findByCustomerReferenceId(customerRef)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private String generateAccountNumber() {
        return "ACCT-" + UUID.randomUUID().toString().substring(0, 12).replace("-", "");
    }
    
    @Override
    public void updateAccount(String accountNumber, ExtendedAccountDTO dto) {
        BankAccount account = accountRepo.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (dto.getAccountType() != null) {
            account.setAccountType(dto.getAccountType());
        }
        if (dto.getStatus() != null) {
            account.setStatus(dto.getStatus());
        }
        if (dto.getBalance() != null) {
            account.setBalance(dto.getBalance());
        }

        accountRepo.save(account);
    }


    
    @Override
    public void deleteAccount(String accountNumber) {
        BankAccount account = accountRepo.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
        accountRepo.delete(account);
    }
    
    @Override
    public List<BankAccount> getAllAccounts() {
        return accountRepo.findAll();
    }

}

