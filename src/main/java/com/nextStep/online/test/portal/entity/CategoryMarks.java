package com.nextStep.online.test.portal.entity;

import com.nextStep.online.test.portal.enums.DeletionStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CategoryMarks extends BaseEntity {
    @ManyToOne
    @JoinColumn(name = "result_id")
    private CandidateResult candidateResult;
    private Integer totalObtainedMarks;
    @ManyToOne
    @JoinColumn(name = "category_id")
    private QuestionCategory questionCategory;
    @Enumerated(value = EnumType.STRING)
    private DeletionStatus deletionStatus = DeletionStatus.NOT_DELETED;
}
