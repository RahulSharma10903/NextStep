package com.nextStep.online.test.portal.constant;

/**
 * Error messages used for throwing exceptions or logging during application failures.
 */
public class ErrorMessage {
    public static final String CANDIDATE_NOT_FOUND = "Candidate Not Found with ";
    public static final String INVALID_FILE_FORMAT = "Excel File is not in Valid Format";
    public static final String CATEGORY_NOT_FOUND = "Category Not Found With Category Name ";
    public static final String INVALID_CELL_DATA_TYPE = "Cell Does Not Contain Valid Data Type";
    public static final String NOT_EXCEL_FILE = "Invalid File Format. Please Upload a Valid Excel File!";
    public static final String CATEGORY_LIST_EMPTY = "Question Category is Empty. Please Upload the Questions First!";
    public static final String EXAM_ALREADY_EXISTS_WITH_EXAM_KEY = "Exam Already Exists With Exam Key ";
    public static final String EXAM_ALREADY_EXISTS_WITH_EXAM_TITLE = "Exam Already Exists With Exam Title %s ";
    public static final String EXAM_NOT_FOUND = "Exam Not Found With ";
    public static final String CANDIDATE_ALREADY_EXISTS_EMAIL_NOT_VERIFIED = "Candidate Already Registered With %s But Please Verify Your Email Id";
    public static final String CANDIDATE_ALREADY_EXISTS = "Candidate Already Exists With %s";
    public static final String CANDIDATE_NOT_REGISTERED = "This Email Is Not Registered";
    public static final String INVALID_VERIFICATION_LINK = "Verification Link Is Not Valid";
    public static final String VERIFICATION_LINK_EXPIRED = "Verification Link Expired! Try Again";
    public static final String INVALID_CREDENTIALS = "Invalid Login Credentials";
    public static final String EARLY_EXAM_LOGIN = "You Are To Early To Attempt Exam. It Will Start At %s (UTC)";
    public static final String CONFIG_KEY_NOT_FOUND = "There Is Not Any Entry For %s In App Configuration Table";
    public static final String QUESTION_WITH_INVALID_NUMBER_OF_ANSWER = "Question Don't have Valid Number of  Answer Cell! Category Name: %s, Cell No: %d, CountOfAnswer: %d";
    public static final String QUESTION_WITH_INVALID_NUMBER_OF_OPTIONS = "Question Don't Have Valid Number of Options %d";
    public static final String MARKS_FIELD_IS_NOT_NUMERIC = "Marks Field is not Numeric";
    public static final String CATEGORY_ALREADY_EXISTS = "Category Already Exists With Name %s";
    public static final String SHEET_WITHOUT_QUESTION = "Sheet %s Does Not have any Valid Number of Records";
    public static final String EXAM_ALREADY_EXISTS_FOR_THIS_TIME_DURATION = "Exam Already Exists for this Time Duration";
    public static final String EXAM_SUBMITTED_AFTER_END_TIME = "Exam Submitted After End Time";
    public static final String EXAM_ALREADY_SUBMITTED = "Exam Already Taken By %s";
    public static final String EXAM_ALREADY_TAKEN = "Exam Already Taken By %s";
    public static final String EXAM_EXPIRED = "Exam Expired";
    public static final String JWT_EXPIRED = "JWT Expired";
    public static final String SOMETHING_WENT_WRONG = "Something went wrong Please try after some time.";
}
