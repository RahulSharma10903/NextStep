package com.nextStep.online.test.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class QuestionCategoryDTO {
    private Long id;
    private String categoryName;
    private List<QuestionDTO> questionList;
    private Map<Long, Long> categoryQuestion;
}
