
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
import java.util.List;

@Service
public class PasswordResetOtpService {

    private final StudentRepository studentRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.otp.expiry-minutes:5}")
    private int otpExpiryMinutes;

    // Rate limit settings
    private static final int OTP_COOLDOWN_SECONDS = 60;
    private static final int MAX_OTP_REQUESTS_PER_HOUR = 5;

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

        String studentRegistrationId = student.getRegistrationId();

        LocalDateTime now = LocalDateTime.now();

        // Check the most recent OTP request
        var latestOtp = otpRepository
                .findTopByRegistrationIdOrderByCreatedAtDesc(
                        studentRegistrationId
                );

        // Enforce 60-second cooldown
        if (latestOtp.isPresent()) {

            LocalDateTime lastRequestTime =
                    latestOtp.get().getCreatedAt();

            LocalDateTime nextAllowedTime =
                    lastRequestTime.plusSeconds(OTP_COOLDOWN_SECONDS);

            if (now.isBefore(nextAllowedTime)) {

                long remainingSeconds =
                        java.time.Duration.between(
                                now,
                                nextAllowedTime
                        ).getSeconds() + 1;

                throw new IllegalArgumentException(
                        "Please wait " + remainingSeconds
                        + " seconds before requesting another OTP."
                );
            }
        }

        // Count OTP requests during the last hour
        LocalDateTime oneHourAgo = now.minusHours(1);

        long requestCount =
                otpRepository.countByRegistrationIdAndCreatedAtAfter(
                        studentRegistrationId,
                        oneHourAgo
                );

        // Enforce maximum 5 requests per hour
        if (requestCount >= MAX_OTP_REQUESTS_PER_HOUR) {

            throw new IllegalArgumentException(
                    "OTP request limit reached. Please try again after one hour."
            );
        }

        // Invalidate previous unused OTPs
        List<PasswordResetOtp> previousOtps =
                otpRepository.findByRegistrationIdAndUsedFalse(
                        studentRegistrationId
                );

        for (PasswordResetOtp previousOtp : previousOtps) {
            previousOtp.setUsed(true);
        }

        otpRepository.saveAll(previousOtps);

        // Generate six-digit OTP
        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        // Hash OTP
        String otpHash = passwordEncoder.encode(otp);

        // Set expiry time
        LocalDateTime expiryTime =
                now.plusMinutes(otpExpiryMinutes);

        // Save new OTP
        PasswordResetOtp passwordResetOtp =
                new PasswordResetOtp(
                        studentRegistrationId,
                        otpHash,
                        expiryTime
                );

        otpRepository.save(passwordResetOtp);

        // Local development only
        System.out.println(
                "LOCAL TEST OTP for "
                + studentRegistrationId
                + ": " + otp
        );

        return "OTP generated successfully. Check backend console.";
    }
}
