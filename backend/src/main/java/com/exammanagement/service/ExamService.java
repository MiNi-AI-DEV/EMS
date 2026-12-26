
package com.exammanagement.service;

import com.exammanagement.dto.ExamResponse;
import com.exammanagement.entity.Exam;
import com.exammanagement.repository.ExamRepository;
import com.exammanagement.repository.QuestionRepository;
import com.exammanagement.repository.ExamAttemptRepository;
import com.exammanagement.repository.StudentAnswerRepository;
import com.exammanagement.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExamService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final StudentAnswerRepository studentAnswerRepository;
    private final StudentRepository studentRepository;

    public ExamService(
            ExamRepository examRepository,
            QuestionRepository questionRepository,
            ExamAttemptRepository examAttemptRepository,
            StudentAnswerRepository studentAnswerRepository,
            StudentRepository studentRepository) {

        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.examAttemptRepository = examAttemptRepository;
        this.studentAnswerRepository = studentAnswerRepository;
        this.studentRepository = studentRepository;
    }

    // Get all active examinations

    @Transactional(readOnly = true)
    public List<ExamResponse> getAvailableExams() {

        return examRepository.findByActiveTrue()
                .stream()
                .map(this::convertToExamResponse)
                .toList();
    }

    // Convert Exam entity into ExamResponse DTO

    private ExamResponse convertToExamResponse(Exam exam) {

        return new ExamResponse(
                exam.getId(),
                exam.getTitle(),
                exam.getDescription(),
                exam.getDurationMinutes(),
                exam.getTotalMarks(),
                exam.getPassingMarks(),
                questionRepository.countByExamId(exam.getId())
        );
    }
}
