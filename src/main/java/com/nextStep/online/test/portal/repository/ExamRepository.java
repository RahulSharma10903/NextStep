package com.nextStep.online.test.portal.repository;

import com.nextStep.online.test.portal.entity.Exam;
import com.nextStep.online.test.portal.enums.ActiveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    boolean existsByTitle(String examTitle);

    boolean existsByExamKey(String examKey);

    Optional<Exam> findByExamKey(String examKey);

    @Query("SELECT e FROM Exam e WHERE e.startTime BETWEEN :startDate AND :endDate")
    List<Exam> findByExamByStartTime(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    long countByActiveStatus(ActiveStatus status);

    List<Exam> findByActiveStatus(ActiveStatus status);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM exam e WHERE :newStartTime <= ADDTIME(e.start_time, SEC_TO_TIME(e.time_in_minutes *60)) AND ADDTIME(:newStartTime,SEC_TO_TIME(:newDuration * 60)) >= e.start_time)", nativeQuery = true)
    Long isExamConflict(@Param("newStartTime") LocalDateTime startTime, @Param("newDuration") long timeInMinutes);
}
