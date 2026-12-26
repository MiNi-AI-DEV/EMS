
package com.exammanagement.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ExamResultResponse(

    Long attemptId,
    Long examId,
    String studentName,
    String registrationId,
    String examTitle,
    int totalQuestions,
    int correctAnswers,
    int incorrectAnswers,
    int unansweredQuestions,
    int totalMarks,
    int obtainedMarks,
    double percentage,
    String grade,
    boolean passed,
    List<Integer> correctQuestionNumbers,
    List<Integer> incorrectQuestionNumbers,
    List<Integer> unansweredQuestionNumbers,
    LocalDateTime submittedAt

) {
}
