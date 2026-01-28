package com.nextStep.online.test.portal.service;

import com.nextStep.online.test.portal.dto.CategoryMarksDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface QuestionService {

    String uploadFile(MultipartFile file);

    List<CategoryMarksDTO> getMarksByCategory();

    long getCountByCategoryAndMarks(long id, int marks);

    long getTotalCount();
}
