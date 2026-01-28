package com.nextStep.online.test.portal.service;

import com.nextStep.online.test.portal.dto.AuthenticationRequest;
import com.nextStep.online.test.portal.dto.CandidateSessionDTO;

public interface AuthService {
    String verifyEmail(String token);
    CandidateSessionDTO startExamSession(AuthenticationRequest authenticationRequest);
    String adminLogin(AuthenticationRequest request);
    String sendVerificationLink(String email);
}
