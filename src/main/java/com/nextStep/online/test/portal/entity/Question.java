package com.nextStep.online.test.portal.entity;

import com.nextStep.online.test.portal.enums.DeletionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Question extends BaseEntity {
    @Column(length = 1000)
    private String questionText;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "question_id")
    private List<QuestionOption> questionOptions;
    private Integer marks;
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "question_category_id")
    private QuestionCategory category;
    private String createdBy;
    private String updatedBy;
    @Enumerated(value = EnumType.STRING)
    private DeletionStatus deletionStatus = DeletionStatus.NOT_DELETED;
}
