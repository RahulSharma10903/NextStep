package com.nextStep.online.test.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExamSectionDTO {
    private Long id;
    private QuestionCategoryDTO category;
    private Integer totalQuestions;
    private Integer questionMarks;
}
