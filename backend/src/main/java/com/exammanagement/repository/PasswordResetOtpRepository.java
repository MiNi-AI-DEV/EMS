
package com.exammanagement.repository;

import com.exammanagement.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PasswordResetOtpRepository
        extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp>
    findTopByRegistrationIdAndUsedFalseOrderByCreatedAtDesc(
            String registrationId
    );

    List<PasswordResetOtp> findByRegistrationIdAndUsedFalse(
            String registrationId
    );

    // Count OTP requests within a specified time
    long countByRegistrationIdAndCreatedAtAfter(
            String registrationId,
            LocalDateTime time
    );

    // Find the most recent OTP request
    Optional<PasswordResetOtp>
    findTopByRegistrationIdOrderByCreatedAtDesc(
            String registrationId
    );
}
