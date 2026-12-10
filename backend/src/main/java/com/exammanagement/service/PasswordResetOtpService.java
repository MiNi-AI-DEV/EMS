package com.exammanagement.service;

import com.exammanagement.entity.PasswordResetOtp;
import com.exammanagement.entity.Student;
import com.exammanagement.repository.PasswordResetOtpRepository;
import com.exammanagement.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class PasswordResetOtpService {

    private final StudentRepository studentRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.otp.expiry-minutes:5}")
    private int otpExpiryMinutes;

    public PasswordResetOtpService(
            StudentRepository studentRepository,
            PasswordResetOtpRepository otpRepository,
            PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String generateOtp(String registrationId, String contactNo) {

        Student student = studentRepository
                .findByRegistrationIdAndContactNo(
                        registrationId,
                        contactNo
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid Registration ID or Mobile Number"
                        )
                );

        // Generate a six-digit OTP
        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        // Hash the OTP before storing it
        String otpHash = passwordEncoder.encode(otp);

        // Set OTP expiry time
        LocalDateTime expiryTime =
                LocalDateTime.now().plusMinutes(otpExpiryMinutes);

        // Save OTP in MySQL
        PasswordResetOtp passwordResetOtp =
                new PasswordResetOtp(
                        student.getRegistrationId(),
                        otpHash,
                        expiryTime
                );

        otpRepository.save(passwordResetOtp);

        // Local development only: display OTP in backend console
        System.out.println(
                "LOCAL TEST OTP for " +
                student.getRegistrationId() +
                ": " + otp
        );

        return "OTP generated successfully. Check backend console.";
    }
}