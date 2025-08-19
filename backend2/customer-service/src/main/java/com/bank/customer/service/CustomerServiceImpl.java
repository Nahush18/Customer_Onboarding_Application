package com.bank.customer.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.bank.customer.dto.CustomerRegistrationDto;
import com.bank.customer.dto.CustomerRequestDto;
import com.bank.customer.entity.Customer;
import com.bank.customer.entity.UserLogin;
import com.bank.customer.otp.OtpStorageService;
import com.bank.customer.repository.CustomerRepository;

import jakarta.transaction.Transactional;

@Service
public class CustomerServiceImpl implements CustomerService {

	private final CustomerRepository repo;
    private final UserLoginRepository userLoginRepo;
    private final BCryptPasswordEncoder passwordEncoder;
    
    @Autowired
    private OtpStorageService otpStorage;
    
    @Autowired
    private EmailSenderService emailSender;

    @Autowired
    private EmailTemplateBuilder emailBuilder;
    
    public CustomerServiceImpl(
        CustomerRepository repo, 
        UserLoginRepository userLoginRepo,
        BCryptPasswordEncoder passwordEncoder
    ) {
        this.repo = repo;
        this.userLoginRepo = userLoginRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String registerCustomer(CustomerRegistrationDto dto) {

        // Unique constraints
        if (repo.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (repo.existsByPhone(dto.getPhone())) {
            throw new RuntimeException("Phone number already exists");
        }

        if (repo.existsByPan(dto.getPan())) {
            throw new RuntimeException("PAN already exists");
        }

        if (repo.existsByAadhaar(dto.getAadhaar())) {
            throw new RuntimeException("Aadhaar already exists");
        }

        // Age validation
        int age = LocalDate.now().getYear() - dto.getDob().getYear();
        if (dto.getDob().plusYears(18).isAfter(LocalDate.now())) {
            throw new RuntimeException("PAN can only be issued to individuals aged 18 or older");
        }

        Customer customer = new Customer();
        customer.setCustomerId("CUST-" + UUID.randomUUID().toString().substring(0, 12).replace("-", ""));
        customer.setFullName(dto.getFullName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setDob(dto.getDob());
        customer.setAddress(dto.getAddress());
        customer.setPan(dto.getPan());
        customer.setAadhaar(dto.getAadhaar());
        customer.setCreatedAt(LocalDateTime.now());
        customer.setKycStatus("PENDING");

        repo.save(customer);

        UserLogin login = new UserLogin();
        login.setEmail(dto.getEmail());
        login.setPassword(passwordEncoder.encode(dto.getPassword()));
        login.setRole("CUSTOMER");
        login.setCustomerReferenceId(customer.getCustomerId());

        userLoginRepo.save(login);

        // Email trigger
        String message = emailBuilder.buildWelcomeCustomer(customer.getFullName(), customer.getCustomerId());
        emailSender.sendEmail(customer.getEmail(), "Welcome to UNS Bank 🎉", message);
        return customer.getCustomerId();
    }

    
    @Override
    public List<Customer> getAllCustomers() {
        return repo.findAll();
    }

    @Override
    public Optional<Customer> getCustomerById(String customerId) {
        return repo.findById(customerId);
    }

    @Override
    @Transactional
    public Customer updateCustomer(String customerId, CustomerRequestDto dto) {
        Customer customer = repo.findById(customerId)
            .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Check uniqueness for email (excluding current customer)
        if (!customer.getEmail().equals(dto.getEmail()) && repo.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already in use by another customer");
        }

        // Check uniqueness for phone
        if (!customer.getPhone().equals(dto.getPhone()) && repo.existsByPhone(dto.getPhone())) {
            throw new RuntimeException("Phone number already in use by another customer");
        }

        // Update fields (excluding customerId)
        customer.setFullName(dto.getFullName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setDob(dto.getDob());
        customer.setAddress(dto.getAddress());
        customer.setPan(dto.getPan());
        customer.setAadhaar(dto.getAadhaar());

        // Sync user__logins
        UserLogin login = userLoginRepo.findByCustomerReferenceId(customerId)
            .orElseThrow(() -> new RuntimeException("User login not found"));

        login.setEmail(dto.getEmail());  // Only if email is allowed to be updated
        userLoginRepo.save(login);

        return repo.save(customer);
    }


    @Override
    @Transactional
    public void deleteCustomer(String customerId) {
        // Delete login entry first
        userLoginRepo.deleteByCustomerReferenceId(customerId);
        // Then delete the customer entry
        repo.deleteById(customerId);
    }
    
    @Override
    public void initiateRegistration(CustomerRegistrationDto dto) {
        // Check for existing email, phone, etc.
        if (repo.existsByEmail(dto.getEmail())) throw new RuntimeException("Email already exists");
        if (repo.existsByPhone(dto.getPhone())) throw new RuntimeException("Phone already exists");
        if (repo.existsByPan(dto.getPan())) throw new RuntimeException("PAN already exists");
        if (repo.existsByAadhaar(dto.getAadhaar())) throw new RuntimeException("Aadhaar already exists");

        if (dto.getDob().plusYears(18).isAfter(LocalDate.now())) {
            throw new RuntimeException("Only 18+ are allowed");
        }

        // Generate OTP
        String otp = String.valueOf((int)(Math.random() * 900000) + 100000); // 6-digit
        otpStorage.storeOtp(dto.getEmail(), otp, dto);

        // Send Email
        String message = "Your OTP for registration is: " + otp + "\nValid for 5 minutes.";
        emailSender.sendEmail(dto.getEmail(), "OTP Verification", message);
    }

    @Override
    @Transactional
    public String verifyOtpAndRegister(String email, String otp) {
        var details = otpStorage.getOtpDetails(email);
        if (details == null) throw new RuntimeException("No OTP sent to this email");
        if (details.getExpiryTime().isBefore(LocalDateTime.now())) throw new RuntimeException("OTP expired");
        if (!details.getOtp().equals(otp)) throw new RuntimeException("Invalid OTP");

        CustomerRegistrationDto dto = details.getDto();

        // Proceed with registration
        Customer customer = new Customer();
        customer.setCustomerId("CUST-" + UUID.randomUUID().toString().substring(0, 12).replace("-", ""));
        customer.setFullName(dto.getFullName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setDob(dto.getDob());
        customer.setAddress(dto.getAddress());
        customer.setPan(dto.getPan());
        customer.setAadhaar(dto.getAadhaar());
        customer.setCreatedAt(LocalDateTime.now());
        customer.setKycStatus("PENDING");

        repo.save(customer);

        UserLogin login = new UserLogin();
        login.setEmail(dto.getEmail());
        login.setPassword(passwordEncoder.encode(dto.getPassword()));
        login.setRole("CUSTOMER");
        login.setCustomerReferenceId(customer.getCustomerId());
        userLoginRepo.save(login);

        otpStorage.removeOtp(email); // Cleanup

        // Send Welcome Email
        String message = emailBuilder.buildWelcomeCustomer(customer.getFullName(), customer.getCustomerId());
        emailSender.sendEmail(dto.getEmail(), "Welcome to YourBank 🎉", message);

        return customer.getCustomerId();
    }


}

