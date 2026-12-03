
package com.exammanagement.repository;

import com.exammanagement.entity.Student;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository
        extends JpaRepository<Student, Long> {

    // Check whether Registration ID already exists
    boolean existsByRegistrationId(String registrationId);

    // Find student using Registration ID
    Optional<Student> findByRegistrationId(String registrationId);

}
