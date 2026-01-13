package com.ecomfood.foodapp.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp_verification")
@Data
public class OTP {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String phone;
    private String email;
    private String otp;
    private LocalDateTime expiryTime;
}
