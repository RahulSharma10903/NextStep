package com.nextStep.online.test.portal.constant;

public class EndpointConstant {
    public static final String EXAM_CONTROLLER_ENDPOINT_V1 = "/api/v1/admin/exam";
    public static final String CANDIDATES_BY_EXAM_STATUS = "/{examId}/candidate";
    public static final String REGISTRATION_STATUS = "/registration-status";
    public static final String CHANGE_REGISTRATION_STATUS = "/toggle-registration";
    public static final String COUNT_ACTIVE_EXAMS = "/count/active-exam";
    public static final String SCHEDULED_EXAMS = "/scheduled-exam";
    public static final String COMPLETED_EXAMS = "/completed-exam";
    public static final String QUESTION_CONTROLLER_ENDPOINT_V1 = "/api/v1/admin/question";
    public static final String UPLOAD_FILE = "/upload-file";
    public static final String CATEGORIES = "/category";
    public static final String QUESTION_COUNT_CATEGORY_MARKS = "/category/{id}/count";
    public static final String QUESTION_COUNT = "/count";
    public static final String EXAM_ACCESS_CONTROLLER_ENDPOINT_V1= "/api/v1/exam";
    public static final String START_EXAM = "/start";
    public static final String CANDIDATE_CONTROLLER_ENDPOINT_V1 = "/api/v1/candidate";
    public static final String COUNT_ACTIVE_CANDIDATES = "/count-active";
    public static final String RESULT_CONTROLLER_ENDPOINT_V1 = "/api/v1/result";
    public static final String DOWNLOAD_RESULT = "/download-result/{examId}";
    public static final String VIEW_RESULT = "/view-result/{examId}";
    public static final String SUBMIT_EXAM = "/submit-exam";
}
