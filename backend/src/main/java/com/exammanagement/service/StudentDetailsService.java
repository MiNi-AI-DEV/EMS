package com.exammanagement.service;

import com.exammanagement.entity.Student;
import com.exammanagement.repository.StudentRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StudentDetailsService implements UserDetailsService {

    private final StudentRepository studentRepository;

    public StudentDetailsService(
            StudentRepository studentRepository) {

        this.studentRepository = studentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(
            String registrationId)
            throws UsernameNotFoundException {

        Student student = studentRepository
                .findByRegistrationId(registrationId)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Student not found"
                        )
                );

        return User.builder()
                .username(student.getRegistrationId())
                .password(student.getPasswordHash())
                .roles("STUDENT")
                .build();
    }
}