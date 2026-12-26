
package com.exammanagement.dto;

public record ExamResponse(

    Long id,
    String title,
    String description,
    int durationMinutes,
    int totalMarks,
    int passingMarks,
    long totalQuestions

) {
}
