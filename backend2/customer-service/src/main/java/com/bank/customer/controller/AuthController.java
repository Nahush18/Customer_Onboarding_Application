package com.bank.customer.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.customer.dto.AdminRegisterDto;
import com.bank.customer.dto.LoginRequestDto;
import com.bank.customer.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api")
@Tag(name = "Auth APIs")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    @Operation(summary = "Customer login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto dto) {
        Map<String, Object> result = authService.loginCustomer(dto.getEmail(), dto.getPassword());

        return result != null
                ? ResponseEntity.ok(result)
                : ResponseEntity.status(401).body("Login failed");
    }


    @PostMapping("/admin/login")
    @Operation(summary = "Admin login")
    public ResponseEntity<?> adminLogin(@RequestBody AdminRegisterDto dto) {
    	  Map<String, Object> result = authService.loginAdmin(dto.getUsername(), dto.getPassword());

          return result != null
                  ? ResponseEntity.ok(result)
                  : ResponseEntity.status(401).body("Login failed");
     }



    @PostMapping("/admin/register")
    @Operation(summary = "Register admin")
    public ResponseEntity<String> registerAdmin(@RequestBody AdminRegisterDto dto) {
        String id = authService.registerAdmin(dto);
        return ResponseEntity.status(201).body("Admin registered with ID: " + id);
    }
}

