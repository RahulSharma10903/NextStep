package com.nextStep.online.test.portal.service;

import com.nextStep.online.test.portal.dto.CandidateDTO;

public interface CandidateService {
    String save(CandidateDTO candidateDTO);

    long countAllActiveCandidate();
}
