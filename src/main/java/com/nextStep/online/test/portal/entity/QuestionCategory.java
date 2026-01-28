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
public class QuestionCategory extends BaseEntity {
    @Column(unique = true)
    private String categoryName;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "category")
    private List<Question> questionList;
    private String createdBy;
    private String updatedBy;
    @Enumerated(value = EnumType.STRING)
    private DeletionStatus deletionStatus = DeletionStatus.NOT_DELETED;
}
