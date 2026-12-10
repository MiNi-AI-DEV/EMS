package com.exammanagement.service;

import com.exammanagement.entity.PasswordResetOtp;
import com.exammanagement.repository.PasswordResetOtpRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PasswordResetOtpVerificationService {

    private final PasswordResetOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetOtpVerificationService(
            PasswordResetOtpRepository otpRepository,
            PasswordEncoder passwordEncoder) {

        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public boolean verifyOtp(String registrationId, String otp) {

        PasswordResetOtp savedOtp = otpRepository
                .findTopByRegistrationIdAndUsedFalseOrderByCreatedAtDesc(
                        registrationId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "OTP not found. Please request a new OTP."
                        )
                );

        // Check whether OTP has expired
        if (LocalDateTime.now().isAfter(savedOtp.getExpiresAt())) {
            throw new IllegalArgumentException(
                    "OTP has expired. Please request a new OTP."
            );
        }

        // Maximum five incorrect attempts
        if (savedOtp.getAttempts() >= 5) {
            throw new IllegalArgumentException(
                    "Maximum OTP attempts exceeded. Request a new OTP."
            );
        }

        // Compare entered OTP with the saved hashed OTP
        boolean matches = passwordEncoder.matches(
                otp,
                savedOtp.getOtpHash()
        );

        if (!matches) {

            savedOtp.setAttempts(
                    savedOtp.getAttempts() + 1
            );

            otpRepository.save(savedOtp);

            throw new IllegalArgumentException(
                    "Incorrect OTP. Please try again."
            );
        }

        return true;
    }
}