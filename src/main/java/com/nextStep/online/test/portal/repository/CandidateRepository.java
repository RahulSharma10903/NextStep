package com.nextStep.online.test.portal.repository;

import com.nextStep.online.test.portal.entity.Candidate;
import com.nextStep.online.test.portal.enums.ActiveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    Optional<Candidate> findByEmail(String email);

    Optional<Candidate> findByMobileNumber(String mobileNumber);

    Optional<Candidate> findByEmailAndActiveStatus(String email, ActiveStatus status);

    long countByActiveStatus(ActiveStatus status);

    @Query(value = "SELECT * FROM candidate " +
            "WHERE id NOT IN (SELECT ce.candidate_id from candidate_exam ce" +
            "LEFT JOIN exam e ON ce.exam_id = e.id" +
            "WHERE e.active_status = 'ACTIVE')" +
            "AND active_status = 'ACTIVE'",nativeQuery = true)
    List<Candidate> findAllByActiveStatus();
}
