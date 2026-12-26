
package com.exammanagement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;

public record AnswerRequest(

    @NotNull(message = "Question ID is required")
    @Positive(message = "Invalid question ID")
    Long questionId,

    @Pattern(
        regexp = "[ABCD]",
        message = "Selected option must be A, B, C or D"
    )
    String selectedOption

) {
}
