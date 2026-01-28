package com.nextStep.online.test.portal.service.impl;

import com.nextStep.online.test.portal.constant.AppConstant;
import com.nextStep.online.test.portal.constant.CacheConstant;
import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.constant.ResponseMessage;
import com.nextStep.online.test.portal.dto.CandidateDTO;
import com.nextStep.online.test.portal.dto.ExamDTO;
import com.nextStep.online.test.portal.dto.ScheduledExamInfo;
import com.nextStep.online.test.portal.entity.AppConfiguration;
import com.nextStep.online.test.portal.entity.Candidate;
import com.nextStep.online.test.portal.entity.CandidateResult;
import com.nextStep.online.test.portal.entity.Exam;
import com.nextStep.online.test.portal.enums.ActiveStatus;
import com.nextStep.online.test.portal.enums.ExamAttemptStatus;
import com.nextStep.online.test.portal.enums.RegistrationStatus;
import com.nextStep.online.test.portal.exception.ConfigurationKeyException;
import com.nextStep.online.test.portal.exception.ExamAlreadyExistsException;
import com.nextStep.online.test.portal.exception.ExamNotFoundException;
import com.nextStep.online.test.portal.exception.NoQuestionCategoryException;
import com.nextStep.online.test.portal.mapper.DTOToEntityMapper;
import com.nextStep.online.test.portal.mapper.EntityToDTOMapper;
import com.nextStep.online.test.portal.repository.*;
import io.programmers.online.test.portal.repository.*;
import com.nextStep.online.test.portal.service.ExamService;
import com.nextStep.online.test.portal.service.MailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Service
@Slf4j
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final DTOToEntityMapper dtoToEntityMapper;
    private final EntityToDTOMapper entityToDtoMapper;
    private final CandidateRepository candidateRepository;
    private final CandidateResultRepository resultRepository;
    private final QuestionCategoryRepository questionCategoryRepository;
    private final AppConfigurationRepository configurationRepository;
    private final MailService mailService;

    public ExamServiceImpl(ExamRepository examRepository, DTOToEntityMapper dtoToEntityMapper, EntityToDTOMapper entityToDtoMapper, CandidateRepository candidateRepository, CandidateResultRepository resultRepository, QuestionCategoryRepository questionCategoryRepository, AppConfigurationRepository configurationRepository, MailService mailService) {
        this.examRepository = examRepository;
        this.dtoToEntityMapper = dtoToEntityMapper;
        this.entityToDtoMapper = entityToDtoMapper;
        this.candidateRepository = candidateRepository;
        this.resultRepository = resultRepository;
        this.questionCategoryRepository = questionCategoryRepository;
        this.configurationRepository = configurationRepository;
        this.mailService = mailService;
    }

    /**
     * Validates exam data before creation.
     * Checks if exam title or key already exists in the system.
     *
     * @param examDTO
     * @throws ExamAlreadyExistsException if title or key already exists
     */
    private void validateExamInfo(ExamDTO examDTO) {
        if (examRepository.existsByTitle(examDTO.getTitle())) {
            log.error("Exam Already Exists With Exam Title {}", examDTO.getTitle());
            throw new ExamAlreadyExistsException(HttpStatus.BAD_REQUEST,
                    String.format(ErrorMessage.EXAM_ALREADY_EXISTS_WITH_EXAM_TITLE, examDTO.getTitle()));
        }
        if (examRepository.existsByExamKey(examDTO.getExamKey())) {
            log.error("Exam Already Exists With Exam Key {}", examDTO.getExamKey());
            throw new ExamAlreadyExistsException(HttpStatus.BAD_REQUEST,
                    ErrorMessage.EXAM_ALREADY_EXISTS_WITH_EXAM_KEY + examDTO.getExamKey());
        }
        if (questionCategoryRepository.count() == 0) {
            log.error("Question Category Table is Empty");
            throw new NoQuestionCategoryException(HttpStatus.BAD_REQUEST,
                    ErrorMessage.CATEGORY_LIST_EMPTY);
        }
        if (examRepository.isExamConflict(examDTO.getStartTime(), examDTO.getTimeInMinutes()) == 1) {
            log.error("Exam Already Exists For This Time Duration {}", examDTO.getStartTime());
            throw new ExamAlreadyExistsException(HttpStatus.BAD_REQUEST,
                    ErrorMessage.EXAM_ALREADY_EXISTS_FOR_THIS_TIME_DURATION);
        }
    }

    /**
     * Creates a new exam with the given details.
     * Also assigns active candidates and sends email notifications.
     * Caches the scheduled exam and clears active exam count caches.
     *
     * @param examDTO the exam data to be saved
     * @return success message after creation
     */
    @Override
    @Caching(
            put = @CachePut(value = CacheConstant.SCHEDULED_EXAM, key = CacheConstant.CACHE_KEY_ALL),
            evict = @CacheEvict(cacheNames = CacheConstant.ACTIVE_EXAM_COUNT, allEntries = true)
    )
    public String createExam(ExamDTO examDTO) {
        validateExamInfo(examDTO);
        log.info("Exam create method invoked for Exam: {}", examDTO.getTitle());
        Exam exam = dtoToEntityMapper.examDtoToEntity(examDTO);
        List<Candidate> candidateList = candidateRepository.findAllByActiveStatus();
        exam.setCandidateList(candidateList);
        Exam savedExam = examRepository.save(exam);
        log.info("Exam is created with Exam Title {}", examDTO.getTitle());
        mailService.sendExamInfo(savedExam, candidateList);
        return ResponseMessage.EXAM_CREATED_SUCCESSFULLY;
    }

    private List<CandidateDTO> getCandidateList(ExamAttemptStatus status, List<CandidateDTO> presentCandidateDTOList, List<CandidateDTO> absentCandidateDTOList) {
        if (status.equals(ExamAttemptStatus.ATTENDED)) {
            return absentCandidateDTOList;
        } else if (status.equals(ExamAttemptStatus.NOT_ATTENDED)) {
            return presentCandidateDTOList;
        }
        if (presentCandidateDTOList.isEmpty()) {
            return absentCandidateDTOList;
        }
        if (absentCandidateDTOList.isEmpty()) {
            return presentCandidateDTOList;
        }
        presentCandidateDTOList.addAll(absentCandidateDTOList);
        return presentCandidateDTOList;
    }

    /**
     * Returns a list of candidates based in their exam attendance status.
     * Converts Candidate entities to DTOs.
     *
     * @param id     the exam ID
     * @param status status that attendance status
     * @return List of candidates for exam according to status
     */
    @Override
    @Cacheable(value = CacheConstant.CANDIDATES_PER_EXAM_VALUE, key = CacheConstant.CANDIDATES_PER_EXAM_KEY)
    public List<CandidateDTO> getCandidatesByAttendanceStatus(Long id, ExamAttemptStatus status) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Exam Not Found With Exam Id {}", id);
                    return new ExamNotFoundException(HttpStatus.NOT_FOUND,
                            ErrorMessage.EXAM_NOT_FOUND + " Id " + id);
                });
        log.info("Fetching Candidates for Exam {} and status {}", exam.getTitle(), status);
        List<Candidate> presentCandidates = resultRepository.findByExam(exam).stream()
                .map(CandidateResult::getCandidate)
                .toList();
        List<String> presentCandidateEmails = presentCandidates.stream()
                .map(Candidate::getEmail)
                .toList();
        List<Candidate> absentCandidates = exam.getCandidateList().stream()
                .filter(candidate -> !presentCandidateEmails.contains(candidate.getEmail()))
                .toList();
        List<CandidateDTO> absentCandidateDTOList = absentCandidates.stream()
                .map(candidate -> {
                    CandidateDTO candidateDTO = entityToDtoMapper.candidateEntityToDTO(candidate);
                    candidateDTO.setStatus(ExamAttemptStatus.NOT_ATTENDED);
                    return candidateDTO;
                }).toList();
        List<CandidateDTO> presentCandidateDTOList = presentCandidates.stream()
                .map(candidate -> {
                    CandidateDTO candidateDTO = entityToDtoMapper.candidateEntityToDTO(candidate);
                    candidateDTO.setStatus(ExamAttemptStatus.ATTENDED);
                    return candidateDTO;
                }).toList();
        return getCandidateList(status, presentCandidateDTOList, absentCandidateDTOList);
    }

    /**
     * Gets the current registration status (ON?OFF) from configuration.
     * Falls back to OFF if config not found or mismatched.
     *
     * @return the current registration status
     */
    @Override
    @Cacheable(value = CacheConstant.REGISTRATION_STATUS)
    public RegistrationStatus getRegistrationStatus() {
        log.info("Fetching Registration Status");
        AppConfiguration appConfiguration = configurationRepository.findByConfigKey(AppConstant.REGISTRATION_STATUS)
                .orElseThrow(() -> {
                    log.error("Configuration Not Exists {}", AppConstant.REGISTRATION_STATUS);
                    return new ConfigurationKeyException(HttpStatus.NOT_FOUND,
                            String.format(ErrorMessage.CONFIG_KEY_NOT_FOUND,
                                    AppConstant.REGISTRATION_STATUS));
                });
        if (appConfiguration.getConfigValue().equalsIgnoreCase(AppConstant.REGISTRATION_ON)) {
            return RegistrationStatus.ON;
        }
        return RegistrationStatus.OFF;
    }

    /**
     * Toggles the registration status between ON and OFF
     * Also updates the cached value.
     *
     * @return success message with the new status
     */
    @Override
    @CachePut(value = CacheConstant.REGISTRATION_STATUS)
    public String changeRegistrationStatus() {
        log.info("Changing registration status");
        AppConfiguration registration = configurationRepository.findByConfigKey(AppConstant.REGISTRATION_STATUS)
                .orElseThrow(() -> {
                    log.error("Configuration Key Not Found {}", AppConstant.REGISTRATION_STATUS);
                    return new ConfigurationKeyException(HttpStatus.NOT_FOUND,
                            String.format(ErrorMessage.CONFIG_KEY_NOT_FOUND,
                                    AppConstant.REGISTRATION_STATUS));
                });
        if (registration.getConfigValue().equalsIgnoreCase(AppConstant.REGISTRATION_ON)) {
            log.debug("Changing Registration Status to {}", RegistrationStatus.OFF);
            registration.setConfigValue(AppConstant.REGISTRATION_OFF);
            configurationRepository.save(registration);
            return String.format(ResponseMessage.REGISTRATION_STATUS_CHANGED_SUCCESSFULLY, RegistrationStatus.OFF.name());
        } else {
            log.debug("Changing Registration status to {}", RegistrationStatus.ON);
            registration.setConfigValue(AppConstant.REGISTRATION_ON);
            configurationRepository.save(registration);
            return String.format(ResponseMessage.REGISTRATION_STATUS_CHANGED_SUCCESSFULLY, RegistrationStatus.OFF);
        }
    }

    /**
     * Count All exams with ACTIVE status
     *
     * @return number of active exams
     */
    @Override
    @Cacheable(value = CacheConstant.ACTIVE_EXAM_COUNT, key = CacheConstant.ACTIVE_EXAM_COUNT)
    public long countActiveExams() {
        log.info("Fetching count of All active exams");
        return examRepository.countByActiveStatus(ActiveStatus.ACTIVE);
    }

    /**
     * Retrieves all exams in the system as ScheduledExamInfo list.
     *
     * @return List of all scheduled exams
     */
    @Override
    @Cacheable(value = CacheConstant.SCHEDULED_EXAM, key = CacheConstant.CACHE_KEY_ALL)
    public List<ScheduledExamInfo> getAllExams() {
        log.info("Fetching all scheduled exams");
        List<Exam> examList = examRepository.findAll();
        return examList.stream()
                .map(exam -> new ScheduledExamInfo(exam.getId(),
                        exam.getTitle(),
                        exam.getStartTime(),
                        exam.getStartTime().plusMinutes(exam.getTimeInMinutes()),
                        exam.getActiveStatus())).toList();
    }

    /**
     * Retrieves all exams marked as completed (IN_ACTIVE)
     *
     * @return list of completed exam details
     */
    @Override
    @Cacheable(value = CacheConstant.COMPLETED_EXAM, key = CacheConstant.CACHE_KEY_ALL)
    public List<ScheduledExamInfo> getCompletedExam() {
        log.info("Fetching all completed exams");
        List<Exam> examList = examRepository.findByActiveStatus(ActiveStatus.IN_ACTIVE);
        return examList.stream()
                .map(exam -> new ScheduledExamInfo(exam.getId(),
                        exam.getTitle(),
                        exam.getStartTime(),
                        exam.getStartTime().plusMinutes(exam.getTimeInMinutes()),
                        exam.getActiveStatus())).toList();
    }

    /**
     * Cron base scheduled task to auto-update exam status.
     */
    @Override
    @Scheduled(cron = "${exam.status.cron}")
    public void changeExamStatus() {
        LocalDateTime currentTime = LocalDateTime.now();
        log.info("Scheduled changeExamStatus method invoked at {}", currentTime.getDayOfMonth() + " " +
                currentTime.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " ," +
                currentTime.getYear() + " At " + currentTime.toLocalTime());
        List<Exam> examList = examRepository.findByActiveStatus(ActiveStatus.ACTIVE);
        examList.forEach(exam -> {
            if (LocalDateTime.now().isAfter(exam.getStartTime().plusMinutes(exam.getTimeInMinutes()))) {
                exam.setActiveStatus(ActiveStatus.IN_ACTIVE);
                exam.setUpdatedAt(LocalDateTime.now());
                log.debug("Status Changed for Exam: {}", exam.getTitle());
                examRepository.save(exam);
            }
        });
    }
}
