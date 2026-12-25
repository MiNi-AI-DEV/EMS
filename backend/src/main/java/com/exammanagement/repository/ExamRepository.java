
package com.exammanagement.repository;

import com.exammanagement.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByActiveTrue();

    Optional<Exam> findByIdAndActiveTrue(Long id);
}
