package com.nextStep.online.test.portal.configuration;

import com.nextStep.online.test.portal.constant.BatchConstant;
import com.nextStep.online.test.portal.entity.QuestionCategory;
import com.nextStep.online.test.portal.exception.InvalidFileFormatException;
import jakarta.persistence.EntityManagerFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import java.io.IOException;

@Configuration
public class BatchConfiguration {

    private final EntityManagerFactory entityManagerFactory;

    public BatchConfiguration(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    @Bean
    public PlatformTransactionManager transactionManager() {
        return new JpaTransactionManager(entityManagerFactory);
    }

    @Bean
    public Job importExcelJob(JobRepository jobRepository, Step step) {
        return new JobBuilder(BatchConstant.BATCH_JOB_NAME, jobRepository)
                .start(step)
                .listener(new JobFailureListener())
                .build();
    }

    @Bean
    public Step importExcelStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, ItemReader<QuestionCategory> reader, ItemProcessor<QuestionCategory, QuestionCategory> processor, ItemWriter<QuestionCategory> writer) throws IOException {
        return new StepBuilder(BatchConstant.BATCH_STEP_NAME, jobRepository)
                .<QuestionCategory, QuestionCategory>chunk(BatchConstant.BATCH_SIZE, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(InvalidFileFormatException.class)
                .skipLimit(BatchConstant.BATCH_SKIP_LIMIT)
                .build();
    }

    @Bean
    @StepScope
    public ItemReader<QuestionCategory> reader(@Value("#{jobParameters['filePath']}") String filePath) throws IOException {
        return new QuestionCategoryReader(new XSSFWorkbook(filePath));
    }

    @Bean
    @StepScope
    public ItemProcessor<QuestionCategory, QuestionCategory> processor() {
        return questionCategory -> questionCategory;
    }

    @Bean
    @StepScope
    public JpaItemWriter<QuestionCategory> jpaWriter() {
        JpaItemWriter<QuestionCategory> writer = new JpaItemWriter<>();
        writer.setEntityManagerFactory(entityManagerFactory);
        return writer;
    }
}
