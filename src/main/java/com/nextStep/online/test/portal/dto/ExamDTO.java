package com.nextStep.online.test.portal.dto;

import com.nextStep.online.test.portal.constant.ValidationConstant;
import com.nextStep.online.test.portal.constant.ValidationMessage;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExamDTO {
    @NotBlank(message = ValidationMessage.INVALID_EXAM_TITLE)
    @Length(min = ValidationConstant.TITLE_MIN_LENGTH, max = ValidationConstant.TITLE_MAX_LENGTH, message = ValidationMessage.INVALID_TITLE_LENGTH)
    private String title;
    @NotBlank(message = ValidationMessage.INVALID_EXAM_KEY)
    @Length(min = ValidationConstant.EXAM_KEY_LENGTH, max = ValidationConstant.EXAM_KEY_LENGTH, message = ValidationMessage.INVALID_EXAM_KEY_LENGTH)
    private String examKey;
    @NotNull(message = ValidationMessage.INVALID_EXAM_TIME)
    @Future(message = ValidationMessage.INVALID_EXAM_TIME_VALUE)
    private LocalDateTime startTime;
    @NotNull(message = ValidationMessage.INVALID_EXAM_DURATION)
    @Positive(message = ValidationMessage.INVALID_EXAM_DURATION_VALUE)
    private Integer timeInMinutes;
    @Range(min = ValidationConstant.MIN_CUTOFF, max = ValidationConstant.MAX_CUTOFF, message = ValidationMessage.INVALID_CUTOFF_VALUE)
    private Integer cutoffMarksInPercentage;
    @NotNull(message = ValidationMessage.INVALID_MARKS)
    @Positive(message = ValidationMessage.INVALID_MARKS_VALUE)
    private Integer totalMarks;
    @NotNull(message = ValidationMessage.INVALID_EXAM_SECTION)
    private List<ExamSectionDTO> examSectionList;
    private LocalDateTime endTime;
}
