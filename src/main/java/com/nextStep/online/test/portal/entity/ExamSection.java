package com.nextStep.online.test.portal.entity;

import com.nextStep.online.test.portal.enums.DeletionStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ExamSection extends BaseEntity {
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "category_id")
    private QuestionCategory questionCategory;
    private Integer totalQuestions;
    private Integer questionMarks;
    private String createdBy;
    private String updatedBy;
    @Enumerated(value = EnumType.STRING)
    private DeletionStatus deletionStatus = DeletionStatus.NOT_DELETED;
}
