package com.exammanagement.controller;

import com.exammanagement.dto.StudentRegistrationRequest;
import com.exammanagement.dto.StudentRegistrationResponse;
import com.exammanagement.dto.StudentLoginRequest;
import com.exammanagement.dto.ForgotPasswordRequest;
import com.exammanagement.dto.VerifyOtpRequest;
import com.exammanagement.dto.ResetPasswordRequest;

import com.exammanagement.service.StudentService;
import com.exammanagement.service.PasswordResetOtpService;
import com.exammanagement.service.PasswordResetOtpVerificationService;
import com.exammanagement.service.PasswordResetService;

import com.exammanagement.service.StudentService.StudentLoginResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final StudentService studentService;
    private final PasswordResetOtpService otpService;
    private final PasswordResetOtpVerificationService otpVerificationService;
    private final PasswordResetService passwordResetService;

    public AuthController(
            StudentService studentService,
            PasswordResetOtpService otpService,
            PasswordResetOtpVerificationService otpVerificationService,
            PasswordResetService passwordResetService) {

        this.studentService = studentService;
        this.otpService = otpService;
        this.otpVerificationService = otpVerificationService;
        this.passwordResetService = passwordResetService;
    }

    // Student Registration
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentRegistrationResponse registerStudent(
            @Valid @RequestBody StudentRegistrationRequest request) {

        return studentService.registerStudent(request);
    }

    // Student Login
    @PostMapping("/login")
    public StudentLoginResponse loginStudent(
            @Valid @RequestBody StudentLoginRequest request) {

        return studentService.loginStudent(
                request.registrationId(),
                request.password()
        );
    }

    // Request OTP
    @PostMapping("/forgot-password/request-otp")
    public String requestOtp(
            @Valid @RequestBody ForgotPasswordRequest request) {

        return otpService.generateOtp(
                request.registrationId(),
                request.contactNo()
        );
    }

    // Verify OTP
    @PostMapping("/forgot-password/verify-otp")
    public String verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        otpVerificationService.verifyOtp(
                request.registrationId(),
                request.otp()
        );

        return "OTP verified successfully.";
    }

    // Reset Password
    @PostMapping("/forgot-password/reset")
    public String resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        return passwordResetService.resetPassword(
                request.registrationId(),
                request.otp(),
                request.newPassword(),
                request.confirmPassword()
        );
    }
}