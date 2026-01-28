package com.nextStep.online.test.portal.service.impl;

import com.nextStep.online.test.portal.constant.CacheConstant;
import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.dto.ExamStartDTO;
import com.nextStep.online.test.portal.dto.QuestionCategoryDTO;
import com.nextStep.online.test.portal.dto.QuestionDTO;
import com.nextStep.online.test.portal.entity.Exam;
import com.nextStep.online.test.portal.entity.ExamSection;
import com.nextStep.online.test.portal.entity.Question;
import com.nextStep.online.test.portal.entity.QuestionCategory;
import com.nextStep.online.test.portal.exception.CategoryNotFoundException;
import com.nextStep.online.test.portal.exception.ExamNotFoundException;
import com.nextStep.online.test.portal.mapper.EntityToDTOMapper;
import com.nextStep.online.test.portal.repository.ExamRepository;
import com.nextStep.online.test.portal.repository.QuestionCategoryRepository;
import com.nextStep.online.test.portal.repository.QuestionRepository;
import com.nextStep.online.test.portal.service.ExamAccessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ExamAccessServiceImpl implements ExamAccessService {

    private final QuestionRepository questionRepository;
    private final EntityToDTOMapper entityToDTOMapper;
    private final ExamRepository examRepository;
    private final QuestionCategoryRepository questionCategoryRepository;
    private final ObjectProvider<ExamAccessService> objectProvider;

    public ExamAccessServiceImpl(QuestionRepository questionRepository, EntityToDTOMapper entityToDTOMapper, ExamRepository examRepository, QuestionCategoryRepository questionCategoryRepository, ObjectProvider<ExamAccessService> objectProvider) {
        this.questionRepository = questionRepository;
        this.entityToDTOMapper = entityToDTOMapper;
        this.examRepository = examRepository;
        this.questionCategoryRepository = questionCategoryRepository;
        this.objectProvider = objectProvider;
    }

    /**
     * Fetches questions based on the given category and marks.
     *
     * @param category the question category
     * @param marks    the number of marks to filter questions
     * @return list questions DTOs matching the criteria
     */
    @Override
    @Cacheable(value = CacheConstant.QUESTION_CATEGORY_CACHE_NAME, key = CacheConstant.QUESTION_CATEGORY_CACHE_KEY)
    public List<QuestionDTO> getQuestionsByCategoryAndMarks(QuestionCategory category, int marks) {
        log.info("Fetching Questions for Category {} and Marks {}", category.getCategoryName(), marks);
        List<Question> questionList = questionRepository.findByCategoryAndMarks(category, marks);
        return questionList.stream()
                .map(entityToDTOMapper::questionEntityToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a randomized list of questions for a specific exam section.
     *
     * @param examSection the exam section
     * @return shuffled list of question DTOs for that section
     */
    private List<QuestionDTO> getQuestionList(ExamSection examSection) {
        Integer marks = examSection.getQuestionMarks();
        String categoryName = examSection.getQuestionCategory().getCategoryName();
        QuestionCategory category = questionCategoryRepository.findByCategoryName(categoryName)
                .orElseThrow(() -> {
                    log.error("Category Not Found {}", categoryName);
                    return new CategoryNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.CATEGORY_NOT_FOUND);
                });
        List<QuestionDTO> questionDTOList = objectProvider.getObject().getQuestionsByCategoryAndMarks(category, marks);
        Collections.shuffle(questionDTOList);
        return questionDTOList.subList(0, examSection.getTotalQuestions());
    }

    /**
     * Groups and collects questions by category from a list of exam sections
     *
     * @param examSectionList list of all exam sections
     * @return list question category DTOs with questions
     */
    private List<QuestionCategoryDTO> getQuestionCategoryList(List<ExamSection> examSectionList) {
        Map<String, QuestionCategoryDTO> map = new HashMap<>();
        for (ExamSection examSection : examSectionList) {
            List<QuestionDTO> questionList = getQuestionList(examSection);
            QuestionCategoryDTO categoryDTO = entityToDTOMapper.questionCategoryEntityToDTO(examSection.getQuestionCategory());
            String categoryName = categoryDTO.getCategoryName();
            if (map.containsKey(categoryName)) {
                categoryDTO = map.get(categoryName);
                List<QuestionDTO> questionDTOList = categoryDTO.getQuestionList();
                questionList.addAll(questionDTOList);
            } else {
                categoryDTO.setCategoryName(categoryName);
            }
            categoryDTO.setQuestionList(questionList);
            map.put(categoryName, categoryDTO);
        }
        List<QuestionCategoryDTO> categoryDTOList = new ArrayList<>();
        for (Map.Entry<String, QuestionCategoryDTO> entry : map.entrySet()) {
            categoryDTOList.add(entry.getValue());
        }
        return categoryDTOList;
    }

    /**
     * Starts the exam by exam key. Retrieves questions grouped by category.
     *
     * @param examKey the unique key to identify the exam
     * @return exam start DTO containing exam ID and list of category-wise questions
     * @throws ExamNotFoundException if no exam is found the given key
     */
    @Override
    public ExamStartDTO startExam(String examKey) {
        Exam exam = examRepository.findByExamKey(examKey)
                .orElseThrow(() -> {
                    log.error("Exam Not Found with Exam key {}", examKey);
                    return new ExamNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.EXAM_NOT_FOUND + examKey);
                });
        log.info("Exam Start Exam for exam {}", exam.getTitle());
        List<QuestionCategoryDTO> categoryDTOList = getQuestionCategoryList(exam.getExamSections());
        return new ExamStartDTO(exam.getId(), categoryDTOList);
    }
}
