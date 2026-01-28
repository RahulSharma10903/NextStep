package com.nextStep.online.test.portal.dto;

import com.nextStep.online.test.portal.enums.ActiveStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ScheduledExamInfo {
    private Long examId;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ActiveStatus status;
}
