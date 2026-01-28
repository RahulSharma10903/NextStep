package com.nextStep.online.test.portal.controller;

import com.nextStep.online.test.portal.constant.EndpointConstant;
import com.nextStep.online.test.portal.constant.ResponseMessage;
import com.nextStep.online.test.portal.dto.ApiResponse;
import com.nextStep.online.test.portal.dto.ExamSubmitDTO;
import com.nextStep.online.test.portal.service.ResultService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(EndpointConstant.RESULT_CONTROLLER_ENDPOINT_V1)
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping(EndpointConstant.DOWNLOAD_RESULT)
    public ResponseEntity<byte[]> downloadResult(@PathVariable("examId") Long examId) {
        byte[] resultPdf = resultService.downloadResult(examId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename("ResultForExamId" + examId).build());
        return ResponseEntity.ok(resultPdf);
    }

    @GetMapping(EndpointConstant.VIEW_RESULT)
    public ResponseEntity<ApiResponse<?>> getResult(@PathVariable("examId") long examId) {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setData(resultService.getResultListByExamId(examId))
                .setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }

    @PostMapping(EndpointConstant.SUBMIT_EXAM)
    public ResponseEntity<ApiResponse<?>> processResult(@RequestBody ExamSubmitDTO examSubmitDTO) {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setData(resultService.processResult(examSubmitDTO))
                .setMessage(ResponseMessage.THANKS));
    }
}
