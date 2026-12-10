package com.exammanagement.service;

import com.exammanagement.entity.PasswordResetOtp;
import com.exammanagement.entity.Student;
import com.exammanagement.repository.PasswordResetOtpRepository;
import com.exammanagement.repository.StudentRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PasswordResetService {

    private final StudentRepository studentRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final PasswordResetOtpVerificationService otpVerificationService;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(
            StudentRepository studentRepository,
            PasswordResetOtpRepository otpRepository,
            PasswordResetOtpVerificationService otpVerificationService,
            PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.otpRepository = otpRepository;
        this.otpVerificationService = otpVerificationService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String resetPassword(
            String registrationId,
            String otp,
            String newPassword,
            String confirmPassword) {

        // Check new password and confirmation
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException(
                    "New Password and Confirm Password do not match."
            );
        }

        // Verify OTP
        otpVerificationService.verifyOtp(registrationId, otp);

        // Find student
        Student student = studentRepository
                .findByRegistrationId(registrationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Student not found."
                        )
                );

        // Encode new password using BCrypt
        String encodedPassword = passwordEncoder.encode(newPassword);

        // Update student's password
        student.setPasswordHash(encodedPassword);

        studentRepository.save(student);

        // Mark OTP as used
        PasswordResetOtp savedOtp = otpRepository
                .findTopByRegistrationIdAndUsedFalseOrderByCreatedAtDesc(
                        registrationId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "OTP is no longer available."
                        )
                );

        savedOtp.setUsed(true);

        otpRepository.save(savedOtp);

        return "Password reset successfully. Please login with your new password.";
    }
}