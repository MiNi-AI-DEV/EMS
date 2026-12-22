
package com.exammanagement.controller;

import com.exammanagement.entity.Student;
import com.exammanagement.repository.StudentRepository;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentDashboardController {

    private final StudentRepository studentRepository;

    public StudentDashboardController(
            StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping("/me")
    public Map<String, String> getStudentDashboard(
            Authentication authentication) {

        String registrationId = authentication.getName();

        Student student = studentRepository
                .findByRegistrationId(registrationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));

        return Map.of(
                "registrationId", student.getRegistrationId(),
                "name", student.getName(),
                "message", "Welcome to your Student Dashboard!"
        );
    }
}
