
package com.exammanagement.controller;

import com.exammanagement.dto.StudentRegistrationRequest;
import com.exammanagement.dto.StudentRegistrationResponse;
import com.exammanagement.dto.StudentLoginRequest;
import com.exammanagement.service.StudentService;
import com.exammanagement.service.StudentService.StudentLoginResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final StudentService studentService;

    public AuthController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Student Registration API
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentRegistrationResponse registerStudent(
            @Valid @RequestBody StudentRegistrationRequest request) {

        return studentService.registerStudent(request);
    }

    // Student Login API
    @PostMapping("/login")
    public StudentLoginResponse loginStudent(
            @Valid @RequestBody StudentLoginRequest request) {

        return studentService.loginStudent(
                request.registrationId(),
                request.password()
        );
    }

}