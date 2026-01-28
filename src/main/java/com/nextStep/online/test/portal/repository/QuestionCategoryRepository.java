package com.nextStep.online.test.portal.repository;

import com.nextStep.online.test.portal.entity.QuestionCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QuestionCategoryRepository extends JpaRepository<QuestionCategory,Long> {
    Optional<QuestionCategory> findByCategoryName(String categoryName);
    boolean existsByCategoryName(String categoryName);
}
