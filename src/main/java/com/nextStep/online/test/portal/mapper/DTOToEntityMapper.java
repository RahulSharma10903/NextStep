package com.nextStep.online.test.portal.mapper;

import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.dto.CandidateDTO;
import com.nextStep.online.test.portal.dto.ExamDTO;
import com.nextStep.online.test.portal.dto.ExamSectionDTO;
import com.nextStep.online.test.portal.dto.QuestionCategoryDTO;
import com.nextStep.online.test.portal.entity.Candidate;
import com.nextStep.online.test.portal.entity.Exam;
import com.nextStep.online.test.portal.entity.ExamSection;
import com.nextStep.online.test.portal.entity.QuestionCategory;
import com.nextStep.online.test.portal.enums.ActiveStatus;
import com.nextStep.online.test.portal.enums.DeletionStatus;
import com.nextStep.online.test.portal.enums.VerificationStatus;
import com.nextStep.online.test.portal.exception.CategoryNotFoundException;
import com.nextStep.online.test.portal.repository.QuestionCategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DTOToEntityMapper {

    private final QuestionCategoryRepository questionCategoryRepository;

    public DTOToEntityMapper(QuestionCategoryRepository questionCategoryRepository) {
        this.questionCategoryRepository = questionCategoryRepository;
    }

    public Exam examDtoToEntity(ExamDTO examDTO) {
        List<ExamSection> examSections = examDTO.getExamSectionList().stream().map(this::examSectionDtoToEntity).toList();
        return new Exam(examDTO.getTitle(),
                examDTO.getExamKey(),
                examDTO.getStartTime().plusHours(5).plusMinutes(30),
                examDTO.getTimeInMinutes(),
                examDTO.getCutoffMarksInPercentage(),
                examDTO.getTotalMarks(),
                examSections,
                null,
                null,
                ActiveStatus.ACTIVE,
                null);
    }

    public ExamSection examSectionDtoToEntity(ExamSectionDTO examSectionDTO) {
        QuestionCategory category = questionCategoryDtoToEntity(examSectionDTO.getCategory());
        return new ExamSection(category,
                examSectionDTO.getTotalQuestions(),
                examSectionDTO.getQuestionMarks(),
                null,
                null,
                DeletionStatus.NOT_DELETED);
    }

    public QuestionCategory questionCategoryDtoToEntity(QuestionCategoryDTO questionCategoryDTO) {
        return questionCategoryRepository.findByCategoryName(questionCategoryDTO.getCategoryName())
                .orElseThrow(() -> new CategoryNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.CATEGORY_NOT_FOUND + questionCategoryDTO.getCategoryName()));
    }

    public Candidate candidateDtoToEntityMapper(CandidateDTO candidateDTO) {
        return new Candidate(candidateDTO.getName(),
                candidateDTO.getEmail(),
                candidateDTO.getMobileNumber(),
                candidateDTO.getCollegeName(),
                candidateDTO.getDegreeName(),
                candidateDTO.getCity(),
                VerificationStatus.NOT_VERIFIED,
                ActiveStatus.IN_ACTIVE);
    }
}
