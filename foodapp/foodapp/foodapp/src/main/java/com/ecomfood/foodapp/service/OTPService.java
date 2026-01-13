package com.ecomfood.foodapp.service;

import com.ecomfood.foodapp.entity.OTP;
import com.ecomfood.foodapp.repository.OTPRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class OTPService {
    @Autowired
    private OTPRepository otpRepository;

    @Autowired
    private EmailService emailService;

    public String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    public void sendOTP(String phoneOrEmail) {
        String otpCode = generateOTP();
        OTP otp = new OTP();
        if(phoneOrEmail.contains("@")) {
            otp.setEmail(phoneOrEmail);
            emailService.sendEmail(phoneOrEmail, "Your OTP Code", "Your OTP is: " + otpCode);
        } else {
            otp.setPhone(phoneOrEmail);
            // For now, we can print to console. Later, integrate SMS
            System.out.println("OTP for " + phoneOrEmail + ": " + otpCode);
        }

        otp.setOtp(otpCode);
        otp.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        otpRepository.save(otp);
    }

    public boolean verifyOTP(String phoneOrEmail, String code) {
        Optional<OTP> otpOptional = phoneOrEmail.contains("@") ?
                otpRepository.findByEmail(phoneOrEmail) :
                otpRepository.findByPhone(phoneOrEmail);

        if(otpOptional.isPresent()) {
            OTP otp = otpOptional.get();
            if(otp.getOtp().equals(code) && otp.getExpiryTime().isAfter(LocalDateTime.now())) {
                otpRepository.delete(otp);
                return true;
            }
        }
        return false;
    }
}
