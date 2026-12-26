
package com.exammanagement.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ExamStartResponse(

    Long attemptId,
    Long examId,
    String title,
    int durationMinutes,
    int totalMarks,
    LocalDateTime startedAt,
    LocalDateTime expiresAt,
    List<QuestionResponse> questions

) {
}
