package com.nextStep.online.test.portal.dto;

import com.nextStep.online.test.portal.constant.ValidationConstant;
import com.nextStep.online.test.portal.constant.ValidationMessage;
import com.nextStep.online.test.portal.enums.ExamAttemptStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CandidateDTO {
    @NotBlank(message = ValidationMessage.INVALID_NAME)
    @Length(min = ValidationConstant.NAME_MIN_LENGTH, max = ValidationConstant.NAME_MAX_LENGTH, message = ValidationMessage.INVALID_NAME_LENGTH)
    private String name;
    @Pattern(regexp = ValidationConstant.EMAIL_REGEXP, message = ValidationMessage.INVALID_MAIL)
    private String email;
    @Pattern(regexp = ValidationConstant.MOBILE_REGEXP, message = ValidationMessage.INVALID_MOBILE_NUMBER)
    private String mobileNumber;
    @NotBlank(message = ValidationMessage.INVALID_COLLEGE_NAME)
    @Length(min = ValidationConstant.COLLEGE_MIN_LENGTH, max = ValidationConstant.COLLEGE_MAX_LENGTH, message = ValidationMessage.INVALID_COLLEGE_NAME_LENGTH)
    private String collegeName;
    @NotBlank(message = ValidationMessage.INVALID_DEGREE_NAME)
    @Length(min = ValidationConstant.DEGREE_MIN_LENGTH, max = ValidationConstant.DEGREE_MAX_LENGTH, message = ValidationMessage.INVALID_DEGREE_NAME_LENGTH)
    private String degreeName;
    @NotBlank(message = ValidationMessage.INVALID_CITY_NAME)
    @Length(min = ValidationConstant.CITY_MIN_LENGTH, max = ValidationConstant.CITY_MAX_LENGTH, message = ValidationMessage.INVALID_CITY_NAME_LENGTH)
    private String city;
    private ExamAttemptStatus status;
    private LocalDateTime createdAt;
}
