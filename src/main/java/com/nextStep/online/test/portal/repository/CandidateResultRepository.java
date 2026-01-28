package com.nextStep.online.test.portal.repository;

import com.nextStep.online.test.portal.entity.Candidate;
import com.nextStep.online.test.portal.entity.CandidateResult;
import com.nextStep.online.test.portal.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateResultRepository extends JpaRepository<CandidateResult, Long> {
    List<CandidateResult> findByExam(Exam exam);

    boolean existsByCandidateAndExam(Candidate candidate, Exam exam);

}
