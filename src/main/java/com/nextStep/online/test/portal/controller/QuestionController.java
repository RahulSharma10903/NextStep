package com.nextStep.online.test.portal.controller;

import com.nextStep.online.test.portal.constant.EndpointConstant;
import com.nextStep.online.test.portal.constant.ResponseMessage;
import com.nextStep.online.test.portal.dto.ApiResponse;
import com.nextStep.online.test.portal.service.QuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(EndpointConstant.QUESTION_CONTROLLER_ENDPOINT_V1)
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping(EndpointConstant.UPLOAD_FILE)
    public ResponseEntity<ApiResponse<?>> uploadFile(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.create().setStatusCode(HttpStatus.OK.value()).setStatus(HttpStatus.OK).setData(questionService.uploadFile(file)).setMessage(ResponseMessage.FILE_UPLOADED_SUCCESSFULLY));
    }

    @GetMapping(EndpointConstant.CATEGORIES)
    public ResponseEntity<ApiResponse<?>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.create().setStatusCode(HttpStatus.OK.value()).setStatus(HttpStatus.OK).setData(questionService.getMarksByCategory()).setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }

    @GetMapping(EndpointConstant.QUESTION_COUNT_CATEGORY_MARKS)
    public ResponseEntity<ApiResponse<?>> getCountByCategoryAndMarks(@PathVariable("id") long id, @RequestParam("marks") int marks) {
        return ResponseEntity.ok(ApiResponse.create().setStatusCode(HttpStatus.OK.value()).setStatus(HttpStatus.OK).setData(questionService.getCountByCategoryAndMarks(id, marks)).setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }

    @GetMapping(EndpointConstant.QUESTION_COUNT)
    public ResponseEntity<ApiResponse<?>> getQuestionCount() {
        return ResponseEntity.ok(ApiResponse.create().setStatusCode(HttpStatus.OK.value()).setStatus(HttpStatus.OK).setData(questionService.getTotalCount()).setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }
}
