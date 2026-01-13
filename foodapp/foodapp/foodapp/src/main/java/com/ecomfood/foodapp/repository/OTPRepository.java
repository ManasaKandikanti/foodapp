package com.ecomfood.foodapp.repository;

import com.ecomfood.foodapp.entity.OTP;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OTPRepository extends JpaRepository<OTP,Long> {
    Optional<OTP> findByPhone(String phone);
    Optional<OTP> findByEmail(String email);
}
