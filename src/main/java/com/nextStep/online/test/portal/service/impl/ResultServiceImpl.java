package com.nextStep.online.test.portal.service.impl;

import com.nextStep.online.test.portal.constant.CacheConstant;
import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.dto.CandidateResultDTO;
import com.nextStep.online.test.portal.dto.ExamSubmitDTO;
import com.nextStep.online.test.portal.dto.QuestionCategoryDTO;
import com.nextStep.online.test.portal.entity.*;
import com.nextStep.online.test.portal.enums.ActiveStatus;
import com.nextStep.online.test.portal.enums.AnswerStatus;
import com.nextStep.online.test.portal.enums.DeletionStatus;
import com.nextStep.online.test.portal.enums.ResultStatus;
import com.nextStep.online.test.portal.repository.*;
import io.programmers.online.test.portal.entity.*;
import io.programmers.online.test.portal.enums.*;
import com.nextStep.online.test.portal.exception.CandidateNotFoundException;
import com.nextStep.online.test.portal.exception.ExamAlreadyTakenException;
import com.nextStep.online.test.portal.exception.ExamNotFoundException;
import com.nextStep.online.test.portal.exception.ExamTimeException;
import com.nextStep.online.test.portal.mapper.EntityToDTOMapper;
import io.programmers.online.test.portal.repository.*;
import com.nextStep.online.test.portal.service.GeneratePDFService;
import com.nextStep.online.test.portal.service.ResultService;
import com.nextStep.online.test.portal.utility.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ResultServiceImpl implements ResultService {

    private final ExamRepository examRepository;
    private final EntityToDTOMapper entitytoDtoMapper;
    private final CandidateRepository candidateRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;
    private final QuestionCategoryRepository categoryRepository;
    private final CandidateResultRepository candidateResultRepository;
    private final JwtUtil jwtUtil;
    private final ObjectProvider<ResultServiceImpl> objectProvider;
    private final GeneratePDFService generatePDFService;

    public ResultServiceImpl(ExamRepository examRepository, EntityToDTOMapper entityToDTOMapper, CandidateRepository candidateRepository, QuestionRepository questionRepository, QuestionOptionRepository optionRepository, QuestionCategoryRepository categoryRepository, CandidateResultRepository candidateResultRepository, JwtUtil jwtUtil, ObjectProvider<ResultServiceImpl> objectProvider, GeneratePDFService generatePDFService) {
        this.examRepository = examRepository;
        this.entitytoDtoMapper = entityToDTOMapper;
        this.candidateRepository = candidateRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.categoryRepository = categoryRepository;
        this.candidateResultRepository = candidateResultRepository;
        this.jwtUtil = jwtUtil;
        this.objectProvider = objectProvider;
        this.generatePDFService = generatePDFService;
    }

    /**
     * Retrieves the list of candidate results for a particular exam
     *
     * @param examId the ID of the exam
     * @return list of CandidateResultDTOs
     */
    @Override
    public List<CandidateResultDTO> getResultListByExamId(Long examId) {
        Exam exam = examRepository.findById(examId).orElseThrow(() -> {
            log.error("Exam Not Found {}", examId);
            return new ExamNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.EXAM_NOT_FOUND + examId);
        });
        log.info("Fetching Exam Results for exam {}",exam.getTitle());
        List<CandidateResult> candidateResultList = candidateResultRepository.findByExam(exam);
        return candidateResultList.stream().map(entitytoDtoMapper::candidateResultEntityToDTO).toList();
    }


    /**
     * Downloads the PDF result for a given exam.
     *
     * @param examId
     * @return byte array of the generated PDF
     */
    @Override
    public byte[] downloadResult(Long examId) {
        Exam exam = examRepository.findById(examId).orElseThrow(() -> {
            log.error("Exam Not Found for Id {}", examId);
            return new ExamNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.EXAM_NOT_FOUND + examId);
        });
        log.info("Download Exam Method invoked for Exam {}",exam.getTitle());
        List<CandidateResult> candidateResultList = candidateResultRepository.findByExam(exam);
        return generatePDFService.generatePdf(candidateResultList, exam);
    }

    /**
     * Retrieves the Exam entity by its ID from the repository
     *
     * @param examId the ID of the exam
     * @return Exam entity
     */
    @Cacheable(value = CacheConstant.EXAM_CACHE, key = CacheConstant.EXAM_CACHE_KEY)
    public Exam getExamByExamId(Long examId) {
        return examRepository.findById(examId).orElseThrow(() -> {
            log.error("Exam not found for Id {}", examId);
            return new ExamNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.EXAM_NOT_FOUND + "Exam Id " + examId);
        });
    }

    /**
     * Validates whether the submission time is before the exam's end time.
     *
     * @param token the JWT token containing submission details
     * @throws ExamTimeException if the submission is after exam end time
     */
    private void validateSubmission(String token, Candidate candidate, Exam exam) {
        LocalDateTime endTime = jwtUtil.extractEndTime(token);
        if (LocalDateTime.now().isAfter(endTime)) {
            log.error("Exam Submitted after End time");
            throw new ExamTimeException(HttpStatus.BAD_REQUEST, ErrorMessage.EXAM_SUBMITTED_AFTER_END_TIME);
        }
        if(candidateResultRepository.existsByCandidateAndExam(candidate,exam)) {
            throw new ExamAlreadyTakenException(HttpStatus.BAD_REQUEST,String.format(ErrorMessage.EXAM_ALREADY_SUBMITTED,candidate.getEmail()));
        }
    }

    /**
     * Processes the submitted exam for a candidate and return the result
     *
     * @param examSubmitDTO the submitted exam data
     * @return CandidateResultDTO containing result data
     */
    @Override
    public CandidateResultDTO processResult(ExamSubmitDTO examSubmitDTO) {
        Long examId = jwtUtil.extractExamId(examSubmitDTO.getToken());
        String candidateEmail = jwtUtil.extractUsername(examSubmitDTO.getToken());
        log.info("Result Processing Start for Candidate {} for Exam {}", candidateEmail, examId);
        Exam exam = objectProvider.getObject().getExamByExamId(examId);
        Candidate candidate = candidateRepository.findByEmail(candidateEmail).orElseThrow(() -> {
            log.error("Candidate Not Found for email {}", candidateEmail);
            return new CandidateNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.CANDIDATE_NOT_FOUND);
        });
        validateSubmission(examSubmitDTO.getToken(),candidate,exam);
        return calculateResult(examSubmitDTO, exam, candidate);
    }

    /**
     * Calculated the candidates result based on submitted answers
     *
     * @param examSubmitDTO the submitted exam data
     * @param exam          the exam Entity
     * @param candidate     the Candidate entity
     * @return CandidateResultDTO with computed marks and status
     */
    private CandidateResultDTO calculateResult(ExamSubmitDTO examSubmitDTO, Exam exam, Candidate candidate) {
        log.info("Calculate Result Method for exam {} and for Candidate {}",exam.getTitle(),candidate.getId());
        List<Long> categoryIdList = examSubmitDTO.getSubmitCategoryList().stream()
                .map(QuestionCategoryDTO::getId)
                .toList();
        Map<Long, QuestionCategory> categoryMap = categoryRepository.findAllById(categoryIdList).stream()
                .collect(Collectors.toMap(QuestionCategory::getId, Function.identity()));
        CandidateResult result = new CandidateResult();
        List<CategoryMarks> categoryMarksList = new ArrayList<>();
        int totalObtainedMarks = 0;
        for (QuestionCategoryDTO submitCategoryDTO : examSubmitDTO.getSubmitCategoryList()) {
            int obtainedMarks = calculateMarks(submitCategoryDTO.getCategoryQuestion());
            CategoryMarks categoryMarks = new CategoryMarks(result,
                    obtainedMarks,
                    categoryMap.get(submitCategoryDTO.getId()),
                    DeletionStatus.NOT_DELETED);
            totalObtainedMarks += obtainedMarks;
            categoryMarksList.add(categoryMarks);
        }
        result.setExam(exam);
        result.setCandidate(candidate);
        result.setObtainedMarks(totalObtainedMarks);
        result.setCategoryMarksList(categoryMarksList);
        result.setStatus(isQualified(candidate.getId(),totalObtainedMarks, exam.getCutOffMarksInPercentage(), exam.getTotalMarks()));
        candidate.setActiveStatus(ActiveStatus.IN_ACTIVE);
        CandidateResult candidateResult = candidateResultRepository.save(result);
        return entitytoDtoMapper.candidateResultEntityToDTO(candidateResult);
    }

    /**
     * Determines whether the candidate is qualified based on obtained marks
     *
     * @param obtainedMarks total marks
     * @param cutOff        the qualifying percentage
     * @param totalMarks    the total marks for the exam
     * @return ResultStatus.QUALIFIED if candidate qualifies, otherwise ResultStatus.NOT_QUALIFIED
     */
    private ResultStatus isQualified(Long candidateId, int obtainedMarks, float cutOff, long totalMarks) {
        float requiredMarks = (totalMarks * cutOff) / 100;
        ResultStatus resultStatus = obtainedMarks >= requiredMarks ? ResultStatus.QUALIFIED
                : ResultStatus.NOT_QUALIFIED;
        log.info("Qualification Check for CandidateId={}, Total Obtained Marks = {}, Cutoff = {}%, total Marks = {}, Qualification status = {}",
                candidateId,obtainedMarks,cutOff,totalMarks,resultStatus);
        return resultStatus;
    }

    /**
     * Calculates marks based on submitted questions and their selected options.
     *
     * @param submitQuestion map of questionId to selected optionId
     * @return total obtained marks
     */
    private int calculateMarks(Map<Long, Long> submitQuestion) {
        log.debug("Calculate Marks invoked");
        int obtainedMarks = 0;
        List<Long> questionIdList = new ArrayList<>();
        List<Long> optionIdList = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : submitQuestion.entrySet()) {
            questionIdList.add(entry.getKey());
            optionIdList.add(entry.getValue());
        }
        Map<Long, Question> questionMap = questionRepository.findAllById(questionIdList).stream()
                .collect(Collectors.toMap(Question::getId, Function.identity()));
        Map<Long, QuestionOption> optionMap = optionRepository.findAllById(optionIdList).stream()
                .collect(Collectors.toMap(QuestionOption::getId, Function.identity()));
        for (Map.Entry<Long, Long> entry : submitQuestion.entrySet()) {
            Long questionId = entry.getKey();
            Long selectedOptionId = entry.getValue();
            Question question = questionMap.get(questionId);
            QuestionOption selectedOption = optionMap.get(selectedOptionId);
            List<Long> optionsIdList = question.getQuestionOptions().stream()
                    .map(BaseEntity::getId)
                    .toList();
            if (isCorrectAnswer(question,selectedOption,optionsIdList)) {
                obtainedMarks += question.getMarks();
            }
        }
        return obtainedMarks;
    }

    private boolean isCorrectAnswer(Question question, QuestionOption selectedOption, List<Long> optionsIdList) {
        return Objects.nonNull(question) &&
                Objects.nonNull(selectedOption) &&
                AnswerStatus.CORRECT.equals(selectedOption.getAnswerStatus()) &&
                optionsIdList.contains(selectedOption.getId());
    }
}

