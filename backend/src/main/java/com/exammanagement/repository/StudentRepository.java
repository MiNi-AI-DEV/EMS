
package com.exammanagement.repository;

import com.exammanagement.entity.Student;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository
        extends JpaRepository<Student, Long> {

    boolean existsByRegistrationId(String registrationId);

}
