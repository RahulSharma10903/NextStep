package com.nextStep.online.test.portal.constant;

/**
 * Constants used for input validation rules and regex patterns.
 */
public class ValidationConstant {
    public static final int NAME_MIN_LENGTH = 3;
    public static final int NAME_MAX_LENGTH = 30;
    public static final int COLLEGE_MIN_LENGTH = 6;
    public static final int COLLEGE_MAX_LENGTH = 40;
    public static final int DEGREE_MIN_LENGTH =  3;
    public static final int DEGREE_MAX_LENGTH = 40;
    public static final int CITY_MIN_LENGTH =  3;
    public static final int CITY_MAX_LENGTH = 12;
    public static final int TITLE_MIN_LENGTH = 5;
    public static final int TITLE_MAX_LENGTH = 30;
    public static final int EXAM_KEY_LENGTH = 10;
    public static final int MIN_CUTOFF = 1;
    public static final int MAX_CUTOFF = 100;
    public static final String EMAIL_REGEXP = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    public static final String MOBILE_REGEXP = "^[0-9]{10}$";
}
