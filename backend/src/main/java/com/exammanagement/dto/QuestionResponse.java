
package com.exammanagement.dto;

public record QuestionResponse(

    Long id,
    String questionText,
    String optionA,
    String optionB,
    String optionC,
    String optionD,
    int marks

) {
}

