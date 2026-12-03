
package com.exammanagement.dto;

import jakarta.validation.constraints.NotBlank;

public record StudentLoginRequest(

        @NotBlank(message = "Registration ID is required")
        String registrationId,

        @NotBlank(message = "Password is required")
        String password

) {}
