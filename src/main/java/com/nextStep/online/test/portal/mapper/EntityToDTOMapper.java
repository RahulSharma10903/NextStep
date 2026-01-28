package com.nextStep.online.test.portal.mapper;

import com.nextStep.online.test.portal.dto.*;
import com.nextStep.online.test.portal.entity.*;
import io.programmers.online.test.portal.dto.*;
import io.programmers.online.test.portal.entity.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EntityToDTOMapper {

    public QuestionCategoryDTO questionCategoryEntityToDTO(QuestionCategory category) {
        return new QuestionCategoryDTO(category.getId(),
                category.getCategoryName(),
                category.getQuestionList().stream()
                        .map(this::questionEntityToDTO)
                        .toList(),
                null);
    }

    public CandidateDTO candidateEntityToDTO(Candidate candidate) {
        return new CandidateDTO(candidate.getName(),
                candidate.getEmail(),
                candidate.getMobileNumber(),
                candidate.getCollegeName(),
                candidate.getDegreeName(),
                candidate.getCity(),
                null,
                candidate.getCreatedAt());
    }

    public QuestionDTO questionEntityToDTO(Question question) {
        List<QuestionOptionDTO> optionList = question.getQuestionOptions().stream()
                .map(this::questionOptionEntityToDTO)
                .collect(Collectors.toList());
        Collections.shuffle(optionList);
        return new QuestionDTO(question.getId(),
                question.getQuestionText(),
                optionList,
                question.getMarks());
    }

    public QuestionOptionDTO questionOptionEntityToDTO(QuestionOption option) {
        return new QuestionOptionDTO(option.getId(),
                option.getOptionText());
    }

    public CategoryMarksDTO categoryMarksEntityToDTO(CategoryMarks categoryMarks) {
        return new CategoryMarksDTO(
                categoryMarks.getId(),
                categoryMarks.getQuestionCategory().getCategoryName(),
                null,
                (long)categoryMarks.getTotalObtainedMarks());
    }

    public CandidateResultDTO candidateResultEntityToDTO(CandidateResult result) {
        return new CandidateResultDTO(null,
                result.getObtainedMarks(),
                result.getStatus(),
                result.getCategoryMarksList()
                        .stream()
                        .map(this::categoryMarksEntityToDTO)
                        .toList());
    }
}
