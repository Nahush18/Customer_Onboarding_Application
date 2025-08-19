package com.bank.customer.otp;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.bank.customer.dto.CustomerRegistrationDto;

@Service
public class OtpStorageService {

    public static class OtpDetails {
        private String otp;
        private LocalDateTime expiryTime;
        private CustomerRegistrationDto dto;

        public OtpDetails(String otp, LocalDateTime expiryTime, CustomerRegistrationDto dto) {
            this.otp = otp;
            this.expiryTime = expiryTime;
            this.dto = dto;
        }

        public String getOtp() { return otp; }
        public LocalDateTime getExpiryTime() { return expiryTime; }
        public CustomerRegistrationDto getDto() { return dto; }
    }

    private final ConcurrentHashMap<String, OtpDetails> otpMap = new ConcurrentHashMap<>();

    public void storeOtp(String email, String otp, CustomerRegistrationDto dto) {
        otpMap.put(email, new OtpDetails(otp, LocalDateTime.now().plusMinutes(5), dto));
    }

    public OtpDetails getOtpDetails(String email) {
        return otpMap.get(email);
    }

    public void removeOtp(String email) {
        otpMap.remove(email);
    }
}
