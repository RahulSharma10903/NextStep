package com.nextStep.online.test.portal.constant;

/**
 * Cache-related constants used @Cacheable, @CachePut, and @CacheEvict annotations.
 */
public class CacheConstant {
    public static final int TIME_TO_LIVE_IN_MINUTES = 10;
    public static final String QUESTION_CATEGORY_CACHE_NAME = "categoryCache";
    public static final String QUESTION_CATEGORY_CACHE_KEY = "#category.id+':'+#marks";
    public static final String QUESTION_CACHE_NAME = "question";
    public static final String QUESTION_CATEGORY_KEY = "#id";
    public static final String ACTIVE_EXAM_COUNT = "activeExamCount";
    public static final String SCHEDULED_EXAM = "scheduledExam";
    public static final String COMPLETED_EXAM = "completedExam";
    public static final String CACHE_KEY_ALL = "'all'";
    public static final String REGISTRATION_STATUS = "registrationStatus";
    public static final String CANDIDATES_PER_EXAM_VALUE = "examCandidates";
    public static final String CANDIDATES_PER_EXAM_KEY = "#id':'#status";
    public static final String EXAM_CACHE = "examCache";
    public static final String EXAM_CACHE_KEY = "exam.#examId";
}
