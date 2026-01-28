package com.nextStep.online.test.portal.configuration;

import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.constant.FileProcessingConstant;
import com.nextStep.online.test.portal.entity.Question;
import com.nextStep.online.test.portal.entity.QuestionCategory;
import com.nextStep.online.test.portal.entity.QuestionOption;
import com.nextStep.online.test.portal.enums.AnswerStatus;
import com.nextStep.online.test.portal.enums.DeletionStatus;
import com.nextStep.online.test.portal.exception.InvalidFileFormatException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.batch.item.ItemReader;
import org.springframework.http.HttpStatus;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@Slf4j
public class QuestionCategoryReader implements ItemReader<QuestionCategory> {
    private final XSSFWorkbook workbook;
    private int currSheetIdx = 0;
    private final int numberOfSheets;

    public QuestionCategoryReader(XSSFWorkbook workbook) {
        this.workbook = workbook;
        this.numberOfSheets = workbook.getNumberOfSheets();
    }

    /**
     * @param cell
     * @return Value inside that cell in String
     */
    private String getCellValue(Cell cell) {
        if (Objects.isNull(cell)) {
            return StringUtils.EMPTY;
        }
        CellType cellType = cell.getCellType();
        return switch (cellType) {
            case NUMERIC -> Double.toString(cell.getNumericCellValue());
            case STRING -> cell.getStringCellValue();
            case BLANK -> StringUtils.EMPTY;
            default -> {
                log.error(ErrorMessage.INVALID_CELL_DATA_TYPE);
                throw new InvalidFileFormatException(HttpStatus.BAD_REQUEST, ErrorMessage.INVALID_CELL_DATA_TYPE);
            }
        };
    }

    /**
     * @param row
     * @param sheetName
     * @return List of Options for a particular question
     */
    private List<QuestionOption> getOptionList(XSSFRow row, String sheetName) {
        List<QuestionOption> optionList = new ArrayList<>();
        int answerCount = 0;
        int optionCount = 0;
        for (int i = 1; i <= FileProcessingConstant.MAX_OPTIONS; i++) {
            XSSFCell cell = row.getCell(i);
            String cellValue = getCellValue(cell);
            if (cellValue.isEmpty()) {
                continue;
            }
            QuestionOption option = new QuestionOption();
            option.setOptionText(cellValue);
            XSSFColor bgColor = cell.getCellStyle().getFillForegroundColorColor();
            if (Objects.nonNull(bgColor)) {
                option.setAnswerStatus(AnswerStatus.CORRECT);
                answerCount++;
            } else {
                option.setAnswerStatus(AnswerStatus.NOT_CORRECT);
            }
            optionList.add(option);
            optionCount++;
        }
        if (answerCount == 0 || answerCount > 1) {
            log.error(String.format(ErrorMessage.QUESTION_WITH_INVALID_NUMBER_OF_ANSWER, answerCount));
            throw new InvalidFileFormatException(HttpStatus.BAD_REQUEST, String.format(ErrorMessage.QUESTION_WITH_INVALID_NUMBER_OF_ANSWER, sheetName, row.getRowNum(), answerCount));
        }
        if (optionCount == 0 || optionCount == 1) {
            log.error(ErrorMessage.QUESTION_WITH_INVALID_NUMBER_OF_OPTIONS, optionCount);
            throw new InvalidFileFormatException(HttpStatus.BAD_REQUEST, String.format(ErrorMessage.QUESTION_WITH_INVALID_NUMBER_OF_OPTIONS, optionCount));
        }
        return optionList;
    }

    /**
     * @param sheet
     * @param category
     * @return List of Questions in particular category
     */
    private List<Question> getQuestionList(XSSFSheet sheet, QuestionCategory category) {
        Iterator<Row> rowIterator = sheet.rowIterator();
        rowIterator.next();
        List<Question> questionList = new ArrayList<>();
        while (rowIterator.hasNext()) {
            XSSFRow row = (XSSFRow) rowIterator.next();
            if (!row.getCell(FileProcessingConstant.MARKS_COLUMN_INDEX).getCellType().equals(CellType.NUMERIC)) {
                log.error(ErrorMessage.MARKS_FIELD_IS_NOT_NUMERIC);
                throw new InvalidFileFormatException(HttpStatus.BAD_REQUEST, ErrorMessage.MARKS_FIELD_IS_NOT_NUMERIC);
            }
            int marks = (int) Double.parseDouble(getCellValue(row.getCell(FileProcessingConstant.MARKS_COLUMN_INDEX)).trim());
            String questionText = getCellValue(row.getCell(FileProcessingConstant.QUESTION_COLUMN_INDEX)).trim();
            List<QuestionOption> optionList = getOptionList(row, sheet.getSheetName());
            Question question = new Question(questionText, optionList, marks, category, null, null, DeletionStatus.NOT_DELETED);
            questionList.add(question);
        }
        return questionList;
    }
    /**
     * @return it returns the question category
     */
    @Override
    public QuestionCategory read() {
        QuestionCategory category = null;
        if (currSheetIdx < numberOfSheets) {
            XSSFSheet sheet = workbook.getSheetAt(currSheetIdx++);
            category = new QuestionCategory();
            category.setCategoryName(sheet.getSheetName().trim());
            category.setDeletionStatus(DeletionStatus.NOT_DELETED);
            List<Question> questionList = getQuestionList(sheet, category);
            category.setQuestionList(questionList);

        }
        return category;
    }
}
