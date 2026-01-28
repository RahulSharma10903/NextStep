package com.nextStep.online.test.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class CandidateSessionDTO {
    private String jwtToken;
    private ZonedDateTime endTime;
    private ZonedDateTime startTime;
}
