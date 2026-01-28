package com.nextStep.online.test.portal.service;

import com.nextStep.online.test.portal.dto.CandidateDTO;
import com.nextStep.online.test.portal.dto.ExamDTO;
import com.nextStep.online.test.portal.dto.ScheduledExamInfo;
import com.nextStep.online.test.portal.enums.ExamAttemptStatus;
import com.nextStep.online.test.portal.enums.RegistrationStatus;

import java.util.List;

public interface ExamService {

    String createExam(ExamDTO examDTO);

    List<CandidateDTO> getCandidatesByAttendanceStatus(Long id, ExamAttemptStatus status);

    RegistrationStatus getRegistrationStatus();

    String changeRegistrationStatus();

    long countActiveExams();

    List<ScheduledExamInfo> getAllExams();

    List<ScheduledExamInfo> getCompletedExam();

    void changeExamStatus();
}
