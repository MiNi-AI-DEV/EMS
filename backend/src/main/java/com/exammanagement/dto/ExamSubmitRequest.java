
package com.exammanagement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record ExamSubmitRequest(

    @NotNull(message = "Attempt ID is required")
    @Positive(message = "Invalid attempt ID")
    Long attemptId,

    @NotNull(message = "Answers are required")
    List<@NotNull @Valid AnswerRequest> answers

) {
}

