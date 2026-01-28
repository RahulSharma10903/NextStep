package com.nextStep.online.test.portal.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.nextStep.online.test.portal.enums.ActiveStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Exam extends BaseEntity {
    @Column(unique = true)
    private String title;
    @Column(unique = true)
    private String examKey;
    private LocalDateTime startTime;
    private Integer timeInMinutes;
    private Integer cutOffMarksInPercentage;
    private Integer totalMarks;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "exam_id")
    private List<ExamSection> examSections;
    private String createdBy;
    private String updatedBy;
    @Enumerated(value = EnumType.STRING)
    private ActiveStatus activeStatus = ActiveStatus.ACTIVE;
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(
            name = "candidate_exam",
            joinColumns = @JoinColumn(name="exam_id"),
            inverseJoinColumns = @JoinColumn(name="candidate_id")
    )
    private List<Candidate> candidateList;
}
