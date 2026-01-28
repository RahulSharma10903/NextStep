package com.nextStep.online.test.portal.service.impl;

import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.constant.ResponseMessage;
import com.nextStep.online.test.portal.dto.CandidateDTO;
import com.nextStep.online.test.portal.entity.Candidate;
import com.nextStep.online.test.portal.enums.ActiveStatus;
import com.nextStep.online.test.portal.enums.VerificationStatus;
import com.nextStep.online.test.portal.exception.CandidateAlreadyExistsException;
import com.nextStep.online.test.portal.mapper.DTOToEntityMapper;
import com.nextStep.online.test.portal.repository.CandidateRepository;
import com.nextStep.online.test.portal.service.CandidateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class CandidateServiceImpl implements CandidateService {

    private final DTOToEntityMapper toEntityMapper;
    private final CandidateRepository candidateRepository;

    public CandidateServiceImpl(DTOToEntityMapper dtotoEntityMapper, CandidateRepository candidateRepository) {
        this.toEntityMapper = dtotoEntityMapper;
        this.candidateRepository = candidateRepository;
    }

    /**
     * Validates a candidate by checking if email already exists.
     * Throws an exception if a candidate is already registered with the given email
     *
     * @param email of the candidate to validate
     */
    private void validateEmail(String email) {
        Optional<Candidate> candidate = candidateRepository.findByEmail(email);
        if (candidate.isPresent()) {
            if (candidate.get().getVerificationStatus().equals(VerificationStatus.NOT_VERIFIED)) {
                log.error("Candidate Already Exists With Email {} But Not Verified", email);
                throw new CandidateAlreadyExistsException(HttpStatus.BAD_REQUEST,
                        String.format(ErrorMessage.CANDIDATE_ALREADY_EXISTS_EMAIL_NOT_VERIFIED, "Email"));
            } else {
                log.error("Candidate Already Exists with Email Id {}", email);
                throw new CandidateAlreadyExistsException(HttpStatus.BAD_REQUEST,
                        String.format(ErrorMessage.CANDIDATE_ALREADY_EXISTS, "Email"));
            }
        }
    }

    /**
     * Validates a candidate by checking if mobile number already exists.
     * Throws an exception if a candidate is already registered with the given mobile number
     *
     * @param mobileNumber of the candidate to validate
     */
    private void validateMobileNumber(String mobileNumber) {
        Optional<Candidate> candidateByMobileNumber = candidateRepository.findByMobileNumber(mobileNumber);
        if (candidateByMobileNumber.isPresent()) {
            if (candidateByMobileNumber.get().getVerificationStatus().equals(VerificationStatus.NOT_VERIFIED)) {
                log.error("Candidate Already Exists with Mobile Number {} But Not Verified", mobileNumber);
                throw new CandidateAlreadyExistsException(HttpStatus.BAD_REQUEST,
                        String.format(ErrorMessage.CANDIDATE_ALREADY_EXISTS_EMAIL_NOT_VERIFIED, "Mobile Number"));
            } else {
                log.error("Candidate Already Exists With Mobile Number {}", mobileNumber);
                throw new CandidateAlreadyExistsException(HttpStatus.BAD_REQUEST,
                        String.format(ErrorMessage.CANDIDATE_ALREADY_EXISTS, "Mobile Number"));
            }
        }
    }

    /**
     * Saves a new candidate after validation and sends a verification email.
     *
     * @param candidateDTO the candidate details to be saved
     * @return Response message indicating if verification link was sent successfully
     */
    @Override
    public String save(CandidateDTO candidateDTO) {
        log.info("Candidate save method invoked for {}", candidateDTO);
        validateEmail(candidateDTO.getEmail());
        validateMobileNumber(candidateDTO.getMobileNumber());
        Candidate candidate = toEntityMapper.candidateDtoToEntityMapper(candidateDTO);
        candidateRepository.save(candidate);
        log.debug("Candidate with emailId {} Stored In the Table", candidateDTO.getEmail());
        return ResponseMessage.CANDIDATE_SAVED_SUCCESSFULLY;
    }

    /**
     * Count the total number of active candidates.
     *
     * @return the count of active candidates
     */
    @Override
    public long countAllActiveCandidate() {
        log.info("Count Active candidate method invoked");
        return candidateRepository.countByActiveStatus(ActiveStatus.ACTIVE);
    }

}
