package com.bank.customer.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.boot.autoconfigure.domain.EntityScan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "customers__table")
public class Customer {
    @Id
    @Column(name = "CUSTOMER_ID")
    private String customerId;

    @NotNull
    @Column(name = "FULL_NAME")
    private String fullName;

    @Email
    @Column(name = "EMAIL")
    private String email;

    @Pattern(regexp = "^\\d{10}$")
    @Column(name = "PHONE")
    private String phone;

    @Column(name = "DOB")
    private LocalDate dob;

    @Column(name = "ADDRESS")
    private String address;
    
    @Column(name = "KYC_STATUS")
    private String kycStatus = "PENDING";  // Default set in entity

    public String getKycStatus() {
		return kycStatus;
	}

	public void setKycStatus(String kycStatus) {
		this.kycStatus = kycStatus;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public LocalDate getDob() {
		return dob;
	}

	public void setDob(LocalDate dob) {
		this.dob = dob;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPan() {
		return pan;
	}

	public void setPan(String pan) {
		this.pan = pan;
	}

	public String getAadhaar() {
		return aadhaar;
	}

	public void setAadhaar(String aadhaar) {
		this.aadhaar = aadhaar;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}")
    @Column(name = "PAN")
    private String pan;

    @Pattern(regexp = "\\d{12}")
    @Column(name = "AADHAAR")
    private String aadhaar;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;
}

