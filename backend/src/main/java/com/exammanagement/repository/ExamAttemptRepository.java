
package com.exammanagement.repository;

import com.exammanagement.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findByStudentIdOrderByStartedAtDesc(Long studentId);

    Optional<ExamAttempt> findByIdAndStudentId(Long attemptId, Long studentId);

    boolean existsByStudentIdAndExamIdAndStatus(
        Long studentId,
        Long examId,
        String status
    );
}
