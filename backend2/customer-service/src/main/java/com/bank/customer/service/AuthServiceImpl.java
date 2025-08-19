package com.bank.customer.service;

import com.bank.customer.security.JwtUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bank.customer.dto.AdminRegisterDto;
import com.bank.customer.entity.Admin;
import com.bank.customer.entity.UserLogin;

@Service
public class AuthServiceImpl implements AuthService {

	private final UserLoginRepository userRepo;
	private final AdminRepository adminRepo;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	private EmailSenderService emailSender;

	@Autowired
	private EmailTemplateBuilder emailBuilder;
	private final JwtUtil jwtUtil;

	public AuthServiceImpl(UserLoginRepository userRepo, AdminRepository adminRepo, PasswordEncoder passwordEncoder,
			JwtUtil jwtUtil) {
		this.userRepo = userRepo;
		this.adminRepo = adminRepo;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtil = jwtUtil;
	}

	@Override
	public Map<String, Object> loginCustomer(String email, String rawPassword) {
		Optional<UserLogin> user = userRepo.findByEmail(email);
		if (user.isPresent() && passwordEncoder.matches(rawPassword, user.get().getPassword())) {

			String token = jwtUtil.generateToken(email, List.of("ROLE_CUSTOMER"));
			String id = user.get().getCustomerReferenceId(); // Assuming getId() returns customer ID
			String role = user.get().getRole(); // Or fetch dynamically if stored in DB

			Map<String, Object> response = new HashMap<>();
			response.put("token", "Bearer " + token);
			response.put("userId", id);
			response.put("role", role);

			return response;
		}
		return null;
	}

	@Override
	public Map<String, Object> loginAdmin(String username, String password) {
		Optional<Admin> adminOpt = adminRepo.findByUsername(username);
		if (adminOpt.isPresent() && adminOpt.get().getPassword().equals(password)) {
			String token = jwtUtil.generateToken(username, List.of("ROLE_ADMIN"));
			String id = adminOpt.get().getAdminId(); // Assuming getId() returns customer ID
			String role = "ADMIN"; // Or fetch dynamically if stored in DB

			Map<String, Object> response = new HashMap<>();
			response.put("token", "Bearer " + token);
			response.put("userId", id);
			response.put("role", role);

			return response;

		}
		return null;
	}

	@Override
	public String registerAdmin(AdminRegisterDto dto) {
		Admin admin = new Admin();
		admin.setAdminId(UUID.randomUUID().toString());
		admin.setUsername(dto.getUsername());
		admin.setPassword(dto.getPassword());
		adminRepo.save(admin);

		// Add to logins
		UserLogin login = new UserLogin();
		login.setEmail(dto.getUsername());
		login.setPassword(passwordEncoder.encode(dto.getPassword()));
		login.setRole("ADMIN");
		login.setCustomerReferenceId(admin.getAdminId());
		userRepo.save(login);

		// Email trigger
		String message = emailBuilder.buildAdminRegistration(dto.getUsername());
		emailSender.sendEmail(dto.getUsername(), "UNS Bank Admin Access", message);
		return admin.getAdminId();
	}
}
