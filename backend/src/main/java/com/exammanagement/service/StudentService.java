
package com.exammanagement.service;

import com.exammanagement.dto.StudentRegistrationRequest;
import com.exammanagement.dto.StudentRegistrationResponse;
import com.exammanagement.entity.Student;
import com.exammanagement.repository.StudentRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentJsonService studentJsonService;

    // Constructor injection
    public StudentService(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder,
            StudentJsonService studentJsonService) {

        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentJsonService = studentJsonService;
    }

    // Student Registration
    @Transactional
    public StudentRegistrationResponse registerStudent(
            StudentRegistrationRequest request) {

        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException(
                    "Password and Confirm Password do not match");
        }

        String registrationId;

        do {
            registrationId = "STU" +
                    UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 8)
                            .toUpperCase();

        } while (studentRepository.existsByRegistrationId(registrationId));

        String encodedPassword =
                passwordEncoder.encode(request.password());

        Student student = new Student(
                registrationId,
                request.name(),
                request.address(),
                request.gender(),
                request.age(),
                request.qualification(),
                request.percentage(),
                request.contactNo(),
                encodedPassword
        );

        studentRepository.save(student);

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {
                            studentJsonService.exportStudentsToJson();

                        } catch (RuntimeException e) {

                            System.err.println(
                                    "JSON export failed: " + e.getMessage()
                            );
                        }
                    }
                }
        );

        return new StudentRegistrationResponse(
                registrationId,
                "Student registered successfully"
        );
    }


    // Student Login
    public StudentLoginResponse loginStudent(
            String registrationId,
            String password) {

        // Find student using Registration ID
        Student student = studentRepository
                .findByRegistrationId(registrationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid Registration ID or Password"
                        )
                );

        // Verify password using BCrypt
        boolean passwordMatches = passwordEncoder.matches(
                password,
                student.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new IllegalArgumentException(
                    "Invalid Registration ID or Password"
            );
        }

        // Return safe student details
        return new StudentLoginResponse(
                student.getRegistrationId(),
                student.getName(),
                "Login successful"
        );
    }


    // Login Response
    public record StudentLoginResponse(
            String registrationId,
            String name,
            String message
    ) {}

}
