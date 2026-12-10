package com.exammanagement.repository;

import com.exammanagement.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetOtpRepository
        extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp>
    findTopByRegistrationIdAndUsedFalseOrderByCreatedAtDesc(
            String registrationId
    );
}
