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
public class CategoryMarksDTO {
    private Long id;
    private String categoryName;
    private List<Integer> marksList;
    private Long obtainedMarks;
}
