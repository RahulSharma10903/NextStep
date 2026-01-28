package com.nextStep.online.test.portal.service;

import com.nextStep.online.test.portal.entity.Candidate;
import com.nextStep.online.test.portal.entity.Exam;

import java.util.List;

public interface MailService {

    void sendAuthLink(String to);

    void sendScheduledExamReminder();

    void sendExamInfo(Exam exam, List<Candidate> candidateList) ;
}
