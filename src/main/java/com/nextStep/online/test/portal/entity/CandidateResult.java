package com.nextStep.online.test.portal.entity;

import com.nextStep.online.test.portal.enums.DeletionStatus;
import com.nextStep.online.test.portal.enums.ResultStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CandidateResult extends BaseEntity {
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;
    private Integer obtainedMarks;
    @Enumerated(value = EnumType.STRING)
    private ResultStatus status;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "candidateResult")
    private List<CategoryMarks> categoryMarksList;
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "exam_id")
    private Exam exam;
    @Enumerated(value = EnumType.STRING)
    private DeletionStatus deletionStatus = DeletionStatus.NOT_DELETED;
}
