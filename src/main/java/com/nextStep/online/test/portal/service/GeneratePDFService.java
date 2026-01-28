package com.nextStep.online.test.portal.service;

import com.nextStep.online.test.portal.entity.CandidateResult;
import com.nextStep.online.test.portal.entity.Exam;

import java.util.List;

public interface GeneratePDFService {
    byte[] generatePdf(List<CandidateResult> candidateResultList, Exam exam);
}
