package com.ecomfood.foodapp.controller;

import com.ecomfood.foodapp.dto.LoginRequest;
import com.ecomfood.foodapp.dto.RegisterRequest;
import com.ecomfood.foodapp.dto.VerifyOtpRequest;
import com.ecomfood.foodapp.entity.User;
import com.ecomfood.foodapp.repository.UserRepository;
import com.ecomfood.foodapp.service.JwtUtil;
import com.ecomfood.foodapp.service.OTPService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private UserRepository userRepository;
    @Autowired private OTPService otpService;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOTP(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone
    ) {
        if (email == null && phone == null) {
            return ResponseEntity.badRequest().body("Email or Phone is required");
        }

        otpService.sendOTP(email != null ? email : phone);
        return ResponseEntity.ok("OTP sent successfully");
    }


    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest req) {

        if (req.getEmail() == null && req.getPhone() == null)
            return ResponseEntity.badRequest().body("Email or Phone is required");

        // Check existing email
        if (req.getEmail() != null &&
                userRepository.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already registered");
        }

        // Check existing phone
        if (req.getPhone() != null &&
                userRepository.findByPhone(req.getPhone()).isPresent()) {
            return ResponseEntity.badRequest().body("Phone already registered");
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole("CUSTOMER");
        user.setVerified(true); // OTP already verified

        userRepository.save(user);

        return ResponseEntity.ok("Registration successful");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {

        Optional<User> userOpt = Optional.empty();

        if (req.getEmail() != null) {
            userOpt = userRepository.findByEmail(req.getEmail());
        } else if (req.getPhone() != null) {
            userOpt = userRepository.findByPhone(req.getPhone());
        }

        if (userOpt.isEmpty())
            return ResponseEntity.status(401).body("User not found");

        User user = userOpt.get();

        if (!user.isVerified())
            return ResponseEntity.status(403).body("Account not verified");

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword()))
            return ResponseEntity.status(401).body("Invalid credentials");

        String token = jwtUtil.generateToken(
                user.getEmail() != null ? user.getEmail() : user.getPhone(),
                user.getRole()
        );

        return ResponseEntity.ok(Map.of("token", token));
    }



    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody VerifyOtpRequest req) {

        String contact = req.getEmail() != null ? req.getEmail() : req.getPhone();

        if (contact == null)
            return ResponseEntity.badRequest().body("Email or Phone is required");

        boolean isValid = otpService.verifyOTP(contact, req.getOtp());

        if (!isValid)
            return ResponseEntity.badRequest().body("Invalid or expired OTP");

        return ResponseEntity.ok("OTP verified successfully");
    }



}
