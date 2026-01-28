package com.nextStep.online.test.portal.constant;

/**
 * Constants used in batch processing configuration and job parameters.
 */
public class BatchConstant {
    public static final String BATCH_FILE_NAME = "questions";
    public static final String BATCH_FILE_EXTENSION = ".xlsx";
    public static final String BATCH_JOB_NAME = "importExcelJob";
    public static final String BATCH_STEP_NAME = "step1";
    public static final String BATCH_FILE_PATH = "filePath";
    public static final String BATCH_FILE_TIME = "currentTimeInMillis";
    public static final int BATCH_SIZE = 10;
    public static final int BATCH_SKIP_LIMIT = 15;
}
