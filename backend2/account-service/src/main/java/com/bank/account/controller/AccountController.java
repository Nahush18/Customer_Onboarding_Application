package com.bank.account.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.account.dto.AccountDTO;
import com.bank.account.dto.ExtendedAccountDTO;
import com.bank.account.entity.BankAccount;
import com.bank.account.service.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Account API")
public class AccountController {

    @Autowired
    private AccountService accountService;
    
    @GetMapping("/all")
    @Operation(summary = "Get list of all accounts")
    public ResponseEntity<List<BankAccount>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }
    
    @PostMapping("/create")
    @Operation(summary = "Create bank account")
    public ResponseEntity<String> create(@RequestBody AccountDTO dto) {
        String accountNumber = accountService.createAccount(dto);
        return ResponseEntity.ok("Account created: " + accountNumber);
    }

    @GetMapping("/{customerRef}")
    @Operation(summary = "Get account by customer reference")
    public ResponseEntity<BankAccount> get(@PathVariable String customerRef) {
        BankAccount account = accountService.getAccountByCustomerRef(customerRef);
        return ResponseEntity.ok(account);
    }
    
    @PutMapping("/update/{accountNumber}")
    @Operation(summary = "Update account type or status using account number")
    public ResponseEntity<?> updateAccount(
            @PathVariable String accountNumber,
            @RequestBody ExtendedAccountDTO dto) {
        accountService.updateAccount(accountNumber, dto);
        return ResponseEntity.ok().build();
    }
     
    @DeleteMapping("/delete/{accountNumber}")
    @Operation(summary = "Delete bank account using account number")
    public ResponseEntity<String> deleteAccount(@PathVariable String accountNumber) {
        accountService.deleteAccount(accountNumber);
        return ResponseEntity.ok("Account deleted successfully");
    }


}

