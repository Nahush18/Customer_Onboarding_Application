package com.bank.customer.service;

import java.util.Map;

import com.bank.customer.dto.AdminRegisterDto;

public interface AuthService {
	Map<String, Object> loginCustomer(String email, String rawPassword);

	Map<String, Object> loginAdmin(String username, String password);

	String registerAdmin(AdminRegisterDto dto);

}
