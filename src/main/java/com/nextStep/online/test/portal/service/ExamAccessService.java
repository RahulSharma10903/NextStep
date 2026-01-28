package com.nextStep.online.test.portal.service;

import com.nextStep.online.test.portal.dto.ExamStartDTO;
import com.nextStep.online.test.portal.dto.QuestionDTO;
import com.nextStep.online.test.portal.entity.QuestionCategory;

import java.util.List;

public interface ExamAccessService {
    ExamStartDTO startExam(String examKey);
    List<QuestionDTO> getQuestionsByCategoryAndMarks(QuestionCategory category, int marks);
}
