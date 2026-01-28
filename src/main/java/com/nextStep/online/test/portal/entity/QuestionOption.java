package com.nextStep.online.test.portal.entity;

import com.nextStep.online.test.portal.enums.AnswerStatus;
import com.nextStep.online.test.portal.enums.DeletionStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class QuestionOption extends BaseEntity {
    private String optionText;
    @Enumerated(value = EnumType.STRING)
    private AnswerStatus answerStatus;
    private String createdBy;
    private String updatedBy;
    @Enumerated(value = EnumType.STRING)
    private DeletionStatus deletionStatus = DeletionStatus.NOT_DELETED;
}
