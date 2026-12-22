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
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final StudentService studentService;
    private final PasswordResetOtpService otpService;
    private final PasswordResetOtpVerificationService otpVerificationService;
    private final PasswordResetService passwordResetService;

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(
            StudentService studentService,
            PasswordResetOtpService otpService,
            PasswordResetOtpVerificationService otpVerificationService,
            PasswordResetService passwordResetService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {

        this.studentService = studentService;
        this.otpService = otpService;
        this.otpVerificationService = otpVerificationService;
        this.passwordResetService = passwordResetService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    // CSRF Token
    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken csrfToken) {

        return csrfToken;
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
            @Valid @RequestBody StudentLoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        Authentication authentication;

        try {

            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.registrationId(),
                            request.password()
                    )
            );

        } catch (AuthenticationException e) {

            throw new IllegalArgumentException(
                    "Invalid Registration ID or Password"
            );
        }

        StudentLoginResponse loginResponse =
                studentService.loginStudent(
                        request.registrationId(),
                        request.password()
                );

        // Create session and rotate session ID
        httpRequest.getSession(true);
        httpRequest.changeSessionId();

        // Remove the previous CSRF token
        new HttpSessionCsrfTokenRepository()
                .saveToken(null, httpRequest, httpResponse);

        // Create authenticated security context
        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        // Save authentication in the server session
        securityContextRepository.saveContext(
                context,
                httpRequest,
                httpResponse
        );

        return loginResponse;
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