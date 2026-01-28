package com.nextStep.online.test.portal.dto;

import com.nextStep.online.test.portal.enums.ResultStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CandidateResultDTO {
    private String candidateName;
    private Integer marksObtained;
    private ResultStatus resultStatus;
    private List<CategoryMarksDTO> categoryMarksList;
}
