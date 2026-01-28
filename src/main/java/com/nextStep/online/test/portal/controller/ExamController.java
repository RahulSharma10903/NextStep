package com.nextStep.online.test.portal.controller;

import com.nextStep.online.test.portal.constant.EndpointConstant;
import com.nextStep.online.test.portal.constant.ResponseMessage;
import com.nextStep.online.test.portal.dto.ApiResponse;
import com.nextStep.online.test.portal.dto.ExamDTO;
import com.nextStep.online.test.portal.enums.ExamAttemptStatus;
import io.programmers.online.test.portal.exception.ValidationErrors;
import com.nextStep.online.test.portal.service.ExamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(EndpointConstant.EXAM_CONTROLLER_ENDPOINT_V1)
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody ExamDTO examDTO, BindingResult result) {
        if (result.hasErrors()) {
            List<ValidationErrors> errorsList = result.getFieldErrors().stream()
                    .map(error -> new ValidationErrors(error.getField(), error.getDefaultMessage())).toList();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.create()
                            .setStatusCode(HttpStatus.BAD_REQUEST.value())
                            .setStatus(HttpStatus.BAD_REQUEST)
                            .setMessage(ResponseMessage.VALIDATION_FAILED)
                            .setErrors(errorsList));
        }
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setMessage(examService.createExam(examDTO)));
    }

    @GetMapping(EndpointConstant.CANDIDATES_BY_EXAM_STATUS)
    public ResponseEntity<ApiResponse<?>> getCandidatesByExamStatus(@PathVariable("examId") Long examId, @RequestParam("candidateStatus") ExamAttemptStatus status) {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setData(examService.getCandidatesByAttendanceStatus(examId, status))
                .setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }

    @GetMapping(EndpointConstant.REGISTRATION_STATUS)
    public ResponseEntity<ApiResponse<?>> getRegistrationStatus() {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setData(examService.getRegistrationStatus())
                .setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }

    @PutMapping(EndpointConstant.CHANGE_REGISTRATION_STATUS)
    public ResponseEntity<ApiResponse<?>> changeRegistrationStatus() {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setMessage(examService.changeRegistrationStatus()));
    }

    @GetMapping(EndpointConstant.COUNT_ACTIVE_EXAMS)
    public ResponseEntity<ApiResponse<?>> countActiveExams() {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setData(examService.countActiveExams())
                .setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }

    @GetMapping(EndpointConstant.SCHEDULED_EXAMS)
    public ResponseEntity<ApiResponse<?>> getScheduledExam() {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setData(examService.getAllExams())
                .setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }

    @GetMapping(EndpointConstant.COMPLETED_EXAMS)
    public ResponseEntity<ApiResponse<?>> getCompletedExamCount() {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setData(examService.getCompletedExam()).
                setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }
}
