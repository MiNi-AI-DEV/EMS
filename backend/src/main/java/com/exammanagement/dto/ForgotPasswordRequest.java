package com.exammanagement.dto;

import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(

        @NotBlank(message = "Registration ID is required")
        String registrationId,

        @NotBlank(message = "Mobile number is required")
        String contactNo

) {}