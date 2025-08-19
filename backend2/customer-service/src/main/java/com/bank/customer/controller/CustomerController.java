package com.bank.customer.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.customer.dto.CustomerRegistrationDto;
import com.bank.customer.dto.CustomerRequestDto;
import com.bank.customer.entity.Customer;
import com.bank.customer.service.CustomerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer API")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @Operation(summary = "Register new customer")
    public ResponseEntity<String> register(@RequestBody @Valid CustomerRegistrationDto dto) {
        String id = service.registerCustomer(dto);
        return ResponseEntity.ok("Customer registered with ID: " + id);
    }

    
    @GetMapping
    @Operation(summary = "Get all customers")
    public ResponseEntity<List<Customer>> getAll() {
        return ResponseEntity.ok(service.getAllCustomers());
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer by ID")
    public ResponseEntity<Customer> getById(@PathVariable String customerId) {
        return ResponseEntity.ok(service.getCustomerById(customerId).orElseThrow());
    }

    @PutMapping("/{customerId}")
    @Operation(summary = "Update customer")
    public ResponseEntity<Customer> update(@PathVariable String customerId, @RequestBody CustomerRequestDto dto) {
        return ResponseEntity.ok(service.updateCustomer(customerId, dto));
    }

    @DeleteMapping("/{customerId}")
    @Operation(summary = "Delete customer")
    public ResponseEntity<Void> delete(@PathVariable String customerId) {
        service.deleteCustomer(customerId);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/initiate-registration")
    @Operation(summary = "New user requests for registration")
    public ResponseEntity<String> initiateRegistration(@RequestBody @Valid CustomerRegistrationDto dto) {
        service.initiateRegistration(dto);
        return ResponseEntity.ok("OTP sent to " + dto.getEmail());
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Verifies OTP for new customer registration")
    public ResponseEntity<String> verifyOtp(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String otp = payload.get("otp");

        String customerId = service.verifyOtpAndRegister(email, otp);
        return ResponseEntity.ok("Customer registered successfully with ID: " + customerId);
    }


}

