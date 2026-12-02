
package com.exammanagement.service;

import com.exammanagement.entity.Student;
import com.exammanagement.repository.StudentRepository;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class StudentJsonService {

    private final StudentRepository studentRepository;
    private final ObjectMapper objectMapper;

    // JSON file location
    private static final Path JSON_FILE =
            Path.of("D:/Github/EMS/data/students.json");

    // Constructor injection
    public StudentJsonService(
            StudentRepository studentRepository,
            ObjectMapper objectMapper) {

        this.studentRepository = studentRepository;
        this.objectMapper = objectMapper;
    }

    // Export all students from MySQL to JSON
    public void exportStudentsToJson() {

        try {

            // Step 1: Fetch all students from MySQL
            List<Student> students =
                    studentRepository.findAll();

            // Step 2: Convert students into safe JSON records
            List<StudentJsonData> studentData = students.stream()
                    .map(student -> new StudentJsonData(
                            student.getId(),
                            student.getRegistrationId(),
                            student.getName(),
                            student.getAddress(),
                            student.getGender(),
                            student.getAge(),
                            student.getQualification(),
                            student.getPercentage(),
                            student.getContactNo(),
                            student.getCreatedAt()
                    ))
                    .toList();

            // Step 3: Create data folder if it doesn't exist
            Files.createDirectories(JSON_FILE.getParent());

            // Step 4: Write formatted JSON file
            objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValue(JSON_FILE.toFile(), studentData);

            System.out.println(
                    "Student data exported successfully to: "
                    + JSON_FILE
            );

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to export student data to JSON", e
            );
        }
    }

    // Safe record: password fields are deliberately excluded
    public record StudentJsonData(
            Long id,
            String registrationId,
            String name,
            String address,
            String gender,
            Integer age,
            String qualification,
            java.math.BigDecimal percentage,
            String contactNo,
            java.time.LocalDateTime createdAt
    ) {
    }
}

