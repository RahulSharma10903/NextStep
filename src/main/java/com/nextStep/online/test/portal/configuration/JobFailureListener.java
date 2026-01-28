package com.nextStep.online.test.portal.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;

@Slf4j
public class JobFailureListener implements JobExecutionListener {
    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Job Started: {}", jobExecution.getJobInstance().getJobName());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        ExitStatus exitStatus = jobExecution.getExitStatus();
        if (exitStatus.equals(ExitStatus.FAILED)) {
            log.info("Job Failed: {}", jobExecution.getJobInstance().getJobName());
            jobExecution.getAllFailureExceptions().forEach(e -> log.error("Exception: {} Message: {}", e.getClass().getSimpleName(), e.getMessage()));
        } else {
            log.info("Job Completed Successfully: {}", jobExecution.getJobInstance().getJobName());
        }
    }
}
