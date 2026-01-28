package com.nextStep.online.test.portal.service.impl;

import com.nextStep.online.test.portal.constant.AppConstant;
import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.constant.ResponseMessage;
import com.nextStep.online.test.portal.dto.AuthenticationRequest;
import com.nextStep.online.test.portal.dto.CandidateSessionDTO;
import com.nextStep.online.test.portal.entity.Candidate;
import com.nextStep.online.test.portal.entity.EmailVerificationToken;
import com.nextStep.online.test.portal.entity.Exam;
import com.nextStep.online.test.portal.enums.ActiveStatus;
import com.nextStep.online.test.portal.enums.VerificationStatus;
import com.nextStep.online.test.portal.enums.VerificationTokenStatus;
import com.nextStep.online.test.portal.exception.*;
import io.programmers.online.test.portal.exception.*;
import com.nextStep.online.test.portal.repository.CandidateRepository;
import com.nextStep.online.test.portal.repository.CandidateResultRepository;
import com.nextStep.online.test.portal.repository.EmailVerificationTokenRepository;
import com.nextStep.online.test.portal.repository.ExamRepository;
import com.nextStep.online.test.portal.service.AuthService;
import com.nextStep.online.test.portal.service.MailService;
import com.nextStep.online.test.portal.utility.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.TextStyle;
import java.util.Locale;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final JwtUtil jwtUtil;
    private final ExamRepository examRepository;
    private final CandidateRepository candidateRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final MailService mailService;
    private final CandidateResultRepository candidateResultRepository;
    @Value("${auth.admin.email}")
    private String adminEmail;
    @Value("${auth.admin.password}")
    private String adminPassword;

    public AuthServiceImpl(JwtUtil jwtUtil, ExamRepository examRepository, CandidateRepository candidateRepository, EmailVerificationTokenRepository emailVerificationTokenRepository, MailService mailService, CandidateResultRepository candidateResultRepository) {
        this.jwtUtil = jwtUtil;
        this.examRepository = examRepository;
        this.candidateRepository = candidateRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.mailService = mailService;
        this.candidateResultRepository = candidateResultRepository;
    }

    /**
     * Validates the Candidate using Email Token.
     * @param token
     * @param verificationToken
     * @throws CandidateNotFoundException if candidate not exists with the given mail
     * @throws InvalidVerificationLinkException if token expires before the verification
     */
    private void validateEmailToken(String token, EmailVerificationToken verificationToken) {
        if (LocalDateTime.now().isAfter(verificationToken.getUpdatedAt().plusMinutes(AppConstant.TIME_EMAIL_VERIFICATION))) {
            verificationToken.setTokenStatus(VerificationTokenStatus.EXPIRED);
            log.error("Verification Token Expired {}", token);
            throw new InvalidVerificationLinkException(HttpStatus.GONE, ErrorMessage.VERIFICATION_LINK_EXPIRED);
        }
        verificationToken.setTokenStatus(VerificationTokenStatus.VERIFIED);
        Candidate candidate = candidateRepository.findByEmail(verificationToken.getEmail())
                .orElseThrow(() -> {
                    log.error("Candidate Not Found {}", verificationToken.getEmail());
                    return new CandidateNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.CANDIDATE_NOT_FOUND + verificationToken.getEmail());
                });
        candidate.setVerificationStatus(VerificationStatus.VERIFIED);
        candidate.setActiveStatus(ActiveStatus.ACTIVE);
        emailVerificationTokenRepository.save(verificationToken);
        candidateRepository.save(candidate);
    }

    /**
     * Verifies a user's email using the token sent during registration.
     *
     * @param token the verification tor
     * @return a success message if verification is completed
     * @throws InvalidVerificationLinkException if the token is invalid or expired
     * @throws CandidateNotFoundException       if candidate is not found by token
     */
    @Override
    public String verifyEmail(String token) {
        EmailVerificationToken emailVerificationToken = emailVerificationTokenRepository.findByToken(token)
                .orElseThrow(() -> {
                    log.error("Invalid Verification Token {}", token);
                    return new InvalidVerificationLinkException(HttpStatus.BAD_REQUEST, ErrorMessage.INVALID_VERIFICATION_LINK);
                });
        validateEmailToken(token, emailVerificationToken);
        return ResponseMessage.REGISTRATION_SUCCESSFUL;
    }

    private void validateExamLogin(Candidate candidate, Exam exam) {
        log.info("Validate Exam Login Method Called For {} and for Exam {}",candidate.getId(),exam.getTitle());
        if (candidateResultRepository.existsByCandidateAndExam(candidate, exam)) {
            log.error("Exam Already Taken By: {}", candidate.getEmail());
            throw new ExamAlreadyTakenException(HttpStatus.BAD_REQUEST,
                    String.format(ErrorMessage.EXAM_ALREADY_TAKEN, candidate.getEmail()));
        }

        if (LocalDateTime.now().isBefore(exam.getStartTime().minusHours(AppConstant.LIMIT_TO_ENTER_EXAM))) {
            log.error("Early Exam login Candidate:{}, Exam:{}, Time:{}", candidate.getEmail(), exam.getTitle(), LocalDateTime.now());
            throw new ExamTimeException(HttpStatus.BAD_REQUEST,
                    String.format(ErrorMessage.EARLY_EXAM_LOGIN,
                            exam.getStartTime().getDayOfMonth() +" "
                                    +exam.getStartTime().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)+", "
                                    +exam.getStartTime().getYear()));
        }

        if (LocalDateTime.now().isAfter(exam.getStartTime().plusMinutes(exam.getTimeInMinutes()))) {
            log.error("Late Exam Login  Candidate: {}, Exam: {}, Time: {}",candidate.getId(),exam.getTitle(),LocalDateTime.now());
            throw new ExamTimeException(HttpStatus.BAD_REQUEST, ErrorMessage.EXAM_EXPIRED);
        }
    }

    /**
     * Starts an exam session for a candidate.
     * Validates the candidate, exam key, and entry timing.
     *
     * @param authenticationRequest contains candidate email and exam key
     * @return CandidateSessionDTO with the token and timings
     * @throws CandidateNotFoundException if candidate is not registered
     * @throws ExamNotFoundException      if exam key is invalid
     * @throws ExamTimeException          if exam is accessed too early
     */

    @Override
    public CandidateSessionDTO startExamSession(AuthenticationRequest authenticationRequest) {
        Candidate candidate = candidateRepository.findByEmailAndActiveStatus(authenticationRequest.getEmail(), ActiveStatus.ACTIVE)
                .orElseThrow(() -> {
                    log.error("Candidate Not Found {}", authenticationRequest.getEmail());
                    return new CandidateNotFoundException(HttpStatus.NOT_FOUND,
                            ErrorMessage.CANDIDATE_NOT_FOUND + authenticationRequest.getEmail());
                });
        Exam exam = examRepository.findByExamKey(authenticationRequest.getPassword())
                .orElseThrow(() -> {
                    log.error("Exam Not Found with Exam Key {}", authenticationRequest.getPassword());
                    return new ExamNotFoundException(HttpStatus.NOT_FOUND,
                            ErrorMessage.EXAM_NOT_FOUND + "Exam Key " + authenticationRequest.getPassword());
                });
        validateExamLogin(candidate, exam);
        LocalDateTime currTime = LocalDateTime.now();
        LocalDateTime examEndTime = exam.getStartTime().plusMinutes(exam.getTimeInMinutes()).plusMinutes(2);
        long durationOfToken = Duration.between(currTime, examEndTime.plusMinutes(AppConstant.EXTRA_PROCESSING_TIME)).getSeconds();
        String token = jwtUtil.generateTokenForExamLogin(authenticationRequest.getEmail(),
                exam.getId(),
                examEndTime,
                durationOfToken);
        return new CandidateSessionDTO(token,
                exam.getStartTime().atZone(ZoneOffset.UTC),
                examEndTime.minusMinutes(2).atZone(ZoneOffset.UTC));
    }

    /**
     * Authenticates an admin using email and password
     * If valid, returns a JWT token with admin duration.
     *
     * @param request contains admin email and password
     * @return a JWT token string
     * @throws InvalidCredentialsException if credentials are invalid
     */
    @Override
    public String adminLogin(AuthenticationRequest request) {
        log.info("Admin Login Method called");
        if (!(request.getEmail().equals(adminEmail) && request.getPassword().equals(adminPassword))) {
            log.error("Invalid Credentials Email:{} And Password:{}", request.getEmail(), request.getPassword());
            throw new InvalidCredentialsException(HttpStatus.BAD_REQUEST, ErrorMessage.INVALID_CREDENTIALS);
        }
        long durationInSeconds = AppConstant.ADMIN_TOKEN_DURATION;
        return jwtUtil.generateTokenForAdminLogin(request.getEmail(), durationInSeconds);
    }

    /**
     * Sends a verification link to the provided email.
     * Retrieves the verification token.
     *
     * @param email the recipient's email
     * @return a success message
     * @throws CandidateNotFoundException if no candidate exists with the email
     */
    @Override
    public String sendVerificationLink(String email) {
        EmailVerificationToken emailNotification = emailVerificationTokenRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Candidate Not Found {}", email);
                    return new CandidateNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.CANDIDATE_NOT_REGISTERED);
                });
        mailService.sendAuthLink(emailNotification.getEmail());
        return ResponseMessage.VERIFICATION_LINK_SENT;
    }
}
