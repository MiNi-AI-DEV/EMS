package com.exammanagement.repository;

import com.exammanagement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByRegistrationId(String registrationId);

    Optional<Student> findByRegistrationId(String registrationId);

    Optional<Student> findByRegistrationIdAndContactNo(
            String registrationId,
            String contactNo
    );
}