package com.nextStep.online.test.portal.controller;

import com.nextStep.online.test.portal.constant.EndpointConstant;
import com.nextStep.online.test.portal.constant.ResponseMessage;
import com.nextStep.online.test.portal.dto.ApiResponse;
import com.nextStep.online.test.portal.service.ExamAccessService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(EndpointConstant.EXAM_ACCESS_CONTROLLER_ENDPOINT_V1)
public class ExamAccessController {

    private final ExamAccessService examAccessService;

    public ExamAccessController(ExamAccessService examAccessService) {
        this.examAccessService = examAccessService;
    }

    @GetMapping(EndpointConstant.START_EXAM)
    public ResponseEntity<ApiResponse<?>> startExam(@RequestParam("examKey") String examKey) {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setData(examAccessService.startExam(examKey))
                .setMessage(ResponseMessage.EXAM_STARTED));
    }
}
