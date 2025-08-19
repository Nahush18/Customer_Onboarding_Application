package com.bank.customer.service;

import java.util.List;
import java.util.Optional;

import com.bank.customer.dto.CustomerRegistrationDto;
import com.bank.customer.dto.CustomerRequestDto;
import com.bank.customer.entity.Customer;

public interface CustomerService {
    String registerCustomer(CustomerRegistrationDto dto);

	List<Customer> getAllCustomers();

	Optional<Customer> getCustomerById(String customerId);

	Customer updateCustomer(String customerId, CustomerRequestDto dto);

	void deleteCustomer(String customerId);
	
	void initiateRegistration(CustomerRegistrationDto dto);  // Only send OTP
    String verifyOtpAndRegister(String email, String otp);   // Verify and register
}

