package com.nextStep.online.test.portal.constant;

/**
 * Constants related to general application configuration such as registration status,
 * token duration, CORS configuration, etc.
 */
public class AppConstant {
    public static final String REGISTRATION_STATUS = "registrationStatus";
    public static final String REGISTRATION_ON = "on";
    public static final String REGISTRATION_OFF = "off";
    public static final long ADMIN_TOKEN_DURATION = 24 * 60 * (long) 60;
    public static final int EXTRA_PROCESSING_TIME = 10;
    public static final int LIMIT_TO_ENTER_EXAM = 1;
    public static final int TIME_EMAIL_VERIFICATION = 10;
    public static final String SCHEDULED_MAIL_TIME = "0 0 9 * * *";
    public static final int EXAM_NOTIFICATION_THREE_DAYS = 3;
    public static final int EXAM_NOTIFICATION_ONE_DAY = 1;
    public static final String DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String ALLOWED_ORIGINS = "http://localhost:4200";
    public static final String PATH_PATTERN = "/api/**";
    public static final String ALLOWED_HEADERS = "*";
    public static final String[] ALLOWED_METHODS = {"GET", "POST", "PUT", "DELETE"};
    public static final String TOKEN_TYPE = "typ";
    public static final String JWT = "JWT";
    public static final String EXAM_ID_CLAIM = "examId";
    public static final String END_TIME_CLAIM = "endTime";
    public static final String AUTHORIZATION = "Authorization";
    public static final String BEARER = "Bearer ";
}
