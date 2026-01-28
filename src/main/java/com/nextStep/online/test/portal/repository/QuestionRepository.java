package com.nextStep.online.test.portal.repository;

import com.nextStep.online.test.portal.entity.Question;
import com.nextStep.online.test.portal.entity.QuestionCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    @Query("SELECT DISTINCT(q.marks) FROM Question q WHERE category= :category")
    List<Integer> findMarksByCategory(@Param("category") QuestionCategory category);

    long countByMarksAndCategory(int marks, QuestionCategory category);

    List<Question> findByCategoryAndMarks(QuestionCategory category, int marks);
    int findMarksById(long id);
}
