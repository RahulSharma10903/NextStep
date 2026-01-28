package com.nextStep.online.test.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExamStartDTO {
    private Long examId;
    private List<QuestionCategoryDTO> questionCategoryList;
}
