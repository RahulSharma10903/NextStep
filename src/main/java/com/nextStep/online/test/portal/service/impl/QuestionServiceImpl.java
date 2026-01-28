package com.nextStep.online.test.portal.service.impl;

import com.nextStep.online.test.portal.constant.BatchConstant;
import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.constant.FileProcessingConstant;
import com.nextStep.online.test.portal.constant.ResponseMessage;
import com.nextStep.online.test.portal.dto.CategoryMarksDTO;
import com.nextStep.online.test.portal.entity.QuestionCategory;
import com.nextStep.online.test.portal.exception.CategoryAlreadyExistsException;
import com.nextStep.online.test.portal.exception.CategoryNotFoundException;
import com.nextStep.online.test.portal.exception.InvalidFileFormatException;
import com.nextStep.online.test.portal.exception.QuestionFileProcessingException;
import com.nextStep.online.test.portal.repository.QuestionCategoryRepository;
import com.nextStep.online.test.portal.repository.QuestionRepository;
import com.nextStep.online.test.portal.service.QuestionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecutionException;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
public class QuestionServiceImpl implements QuestionService {

    @Value("${excel.file.format}")
    private String excelFileFormat;
    @Value("${excel.sheet.format}")
    private List<String> expectedHeader;

    private final QuestionCategoryRepository questionCategoryRepository;
    private final QuestionRepository questionRepository;
    private final JobLauncher jobLauncher;
    private final Job importExcelJob;

    public QuestionServiceImpl(QuestionCategoryRepository questionCategoryRepository, QuestionRepository questionRepository, JobLauncher jobLauncher, Job importExcelJob) {
        this.questionCategoryRepository = questionCategoryRepository;
        this.questionRepository = questionRepository;
        this.jobLauncher = jobLauncher;
        this.importExcelJob = importExcelJob;
    }

    /**
     * This method is used to validate the file format
     *
     * @param file
     * @throws IOException if file not exists
     */
    private void validateFile(MultipartFile file) throws IOException {
        String contentType = file.getContentType();
        if (Objects.isNull(contentType) || !contentType.equals(excelFileFormat)) {
            log.error("Error:{} File Name:{}", ErrorMessage.NOT_EXCEL_FILE, file.getName());
            throw new InvalidFileFormatException(HttpStatus.BAD_REQUEST, String.format(ErrorMessage.NOT_EXCEL_FILE));
        }
        XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream());
        int numberOfSheets = workbook.getNumberOfSheets();
        for (int i = 0; i < numberOfSheets; i++) {
            XSSFSheet sheet = workbook.getSheetAt(i);
            String sheetName = sheet.getSheetName().trim();
            long numberOfRecords = sheet.getPhysicalNumberOfRows();
            if (numberOfRecords == 0 || numberOfRecords == 1) {
                log.error("Error:{} File Name:{}", String.format(ErrorMessage.SHEET_WITHOUT_QUESTION, sheetName), file.getName());
                throw new InvalidFileFormatException(HttpStatus.BAD_REQUEST, String.format(ErrorMessage.SHEET_WITHOUT_QUESTION, sheetName));
            }
            if (questionCategoryRepository.existsByCategoryName(sheetName)) {
                log.error("Error:{} File Name:{}", String.format(ErrorMessage.CATEGORY_ALREADY_EXISTS, sheetName), file.getName());
                throw new CategoryAlreadyExistsException(HttpStatus.BAD_REQUEST, String.format(ErrorMessage.CATEGORY_ALREADY_EXISTS, sheetName));
            }
            XSSFRow row = sheet.getRow(FileProcessingConstant.HEADER_ROW_INDEX);
            if (Objects.isNull(row)) {
                log.error("Error:{} File Name:{}", String.format(ErrorMessage.INVALID_FILE_FORMAT + " Sheet Name: %s\n Error: Header Row is Null", sheet.getSheetName()), file.getName());
                throw new InvalidFileFormatException(HttpStatus.BAD_REQUEST, String.format(ErrorMessage.INVALID_FILE_FORMAT + " Sheet Name: %s" + " Error: Header Row is Null", sheet.getSheetName()));
            }
            for (int j = 0; j < expectedHeader.size(); j++) {
                XSSFCell cell = row.getCell(j);
                if (Objects.isNull(cell)) {
                    log.error("Error:{} File Name:{}", String.format(ErrorMessage.INVALID_FILE_FORMAT + " Sheet Name: %s\n Error: Cell in Header Row is Null", sheet.getSheetName()), file.getName());
                    throw new InvalidFileFormatException(HttpStatus.BAD_REQUEST, String.format(ErrorMessage.INVALID_FILE_FORMAT + " Sheet Name: %s" + " Error: Cell in Header Row is Null", sheet.getSheetName()));
                }
                if (!cell.getStringCellValue().trim().equals(expectedHeader.get(j))) {
                    log.error("Error:{} File Name:{}", String.format(ErrorMessage.INVALID_FILE_FORMAT + " Sheet Name: %s\n Error: Cell Value not Matched With %s", sheet.getSheetName(), expectedHeader.get(j)), file.getName());
                    throw new InvalidFileFormatException(HttpStatus.BAD_REQUEST, String.format(ErrorMessage.INVALID_FILE_FORMAT + " Sheet Name: %s " + "Error: Cell Value not Matched With %s", sheet.getSheetName(), expectedHeader.get(j)));
                }
            }
        }
    }

    /**
     * @param file
     * @return String Whether the file is successfully upload or not
     */
    @Override
    public String uploadFile(MultipartFile file) {
        XSSFWorkbook workbook = null;
        File tempFile = null;
        FileOutputStream out = null;
        try {
            validateFile(file);
            workbook = new XSSFWorkbook(file.getInputStream());
            tempFile = File.createTempFile(BatchConstant.BATCH_FILE_NAME, BatchConstant.BATCH_FILE_EXTENSION);
            out = new FileOutputStream(tempFile);
            workbook.write(out);
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString(BatchConstant.BATCH_FILE_PATH, tempFile.getAbsolutePath())
                    .addLong(BatchConstant.BATCH_FILE_TIME, System.currentTimeMillis())
                    .toJobParameters();
            jobLauncher.run(importExcelJob, jobParameters);
            return ResponseMessage.FILE_UPLOADED_SUCCESSFULLY;
        } catch (IOException | JobExecutionException e) {
            log.error("Exception:{} Filename:{}", e.getMessage(), file.getName());
            throw new QuestionFileProcessingException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } finally {
            IOUtils.closeQuietly(workbook);
            IOUtils.closeQuietly(out);
            if (Objects.nonNull(tempFile) && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * @return This returns List Category Marks DTO
     */
    @Override
    public List<CategoryMarksDTO> getMarksByCategory() {
        List<QuestionCategory> questionCategoryList = questionCategoryRepository.findAll();
        if (questionCategoryList.isEmpty()) {
            log.error("Error:{}", ErrorMessage.CATEGORY_LIST_EMPTY);
            throw new CategoryNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.CATEGORY_LIST_EMPTY);
        }
        return questionCategoryList.stream().map(category ->
                new CategoryMarksDTO(category.getId(),
                        category.getCategoryName(),
                        questionRepository.findMarksByCategory(category),
                        null)).toList();
    }

    /**
     * @param id
     * @param marks
     * @return count of questions according to question category and marks
     */
    @Override
    public long getCountByCategoryAndMarks(long id, int marks) {
        Optional<QuestionCategory> category = questionCategoryRepository.findById(id);
        if (category.isEmpty()) {
            log.error("Question Bank is Empty");
            throw new CategoryNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.CATEGORY_NOT_FOUND);
        }
        return questionRepository.countByMarksAndCategory(marks, category.get());
    }

    /**
     * @return the count of questions
     */
    @Override
    public long getTotalCount() {
        return questionRepository.count();
    }
}
