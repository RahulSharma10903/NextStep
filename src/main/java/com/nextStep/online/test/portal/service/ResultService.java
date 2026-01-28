package com.nextStep.online.test.portal.service;

import com.nextStep.online.test.portal.dto.CandidateResultDTO;
import com.nextStep.online.test.portal.dto.ExamSubmitDTO;

import java.util.List;

public interface ResultService {
    List<CandidateResultDTO> getResultListByExamId(Long examId);

    byte[] downloadResult(Long examId);

    CandidateResultDTO processResult(ExamSubmitDTO examSubmitDTO);
}
