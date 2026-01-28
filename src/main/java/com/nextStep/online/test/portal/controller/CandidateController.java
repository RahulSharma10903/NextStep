package com.nextStep.online.test.portal.controller;

import com.nextStep.online.test.portal.constant.EndpointConstant;
import com.nextStep.online.test.portal.constant.ResponseMessage;
import com.nextStep.online.test.portal.dto.ApiResponse;
import com.nextStep.online.test.portal.dto.CandidateDTO;
import io.programmers.online.test.portal.exception.ValidationErrors;
import com.nextStep.online.test.portal.service.CandidateService;
import com.nextStep.online.test.portal.service.MailService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(EndpointConstant.CANDIDATE_CONTROLLER_ENDPOINT_V1)
public class CandidateController {

    private final CandidateService candidateService;
    private final MailService mailService;

    public CandidateController(CandidateService candidateService, MailService mailService) {
        this.candidateService = candidateService;
        this.mailService = mailService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> save(@Valid @RequestBody CandidateDTO candidateDTO, BindingResult result) {
        if (result.hasErrors()) {
            List<ValidationErrors> errorsList = result.getFieldErrors().stream()
                    .map(error -> new ValidationErrors(error.getField(), error.getDefaultMessage()))
                    .toList();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.create()
                            .setStatusCode(HttpStatus.BAD_REQUEST.value())
                            .setStatus(HttpStatus.BAD_REQUEST)
                            .setMessage(ResponseMessage.VALIDATION_FAILED)
                            .setErrors(errorsList));
        }
        candidateService.save(candidateDTO);
        mailService.sendAuthLink(candidateDTO.getEmail());
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setMessage(ResponseMessage.VERIFICATION_LINK_SENT));
    }

    @GetMapping(EndpointConstant.COUNT_ACTIVE_CANDIDATES)
    public ResponseEntity<ApiResponse<?>> countActiveCandidate() {
        return ResponseEntity.ok(ApiResponse.create()
                .setStatusCode(HttpStatus.OK.value())
                .setStatus(HttpStatus.OK)
                .setData(candidateService.countAllActiveCandidate())
                .setMessage(ResponseMessage.DATA_SUCCESSFULLY_FETCHED));
    }
}
