package com.nextStep.online.test.portal.service.impl;

import com.nextStep.online.test.portal.constant.FileProcessingConstant;
import com.nextStep.online.test.portal.entity.CandidateResult;
import com.nextStep.online.test.portal.entity.Exam;
import com.nextStep.online.test.portal.exception.PDFFileException;
import com.nextStep.online.test.portal.service.GeneratePDFService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
public class GeneratePDFServiceImpl implements GeneratePDFService {

    @Value("${result.pdf.headers}")
    private String[] headers;
    @Value("${nextstep.logo}")
    private String imageUrl;

    /**
     * Adds the heading section to the PDF results sheet for the specified exam.
     *
     * @param contentStream the PDF content stream
     * @param exam          the exam entity to fetch heading information
     * @throws IOException if any I/O error occurs while writing to the PDF
     */
    private void addExamInfo(PDPageContentStream contentStream, Exam exam) throws IOException {
        log.info("Adding Exam Info to the PDF for Exam {}",exam.getTitle());
        PDType1Font font = PDType1Font.HELVETICA;
        LocalDateTime examTime = exam.getStartTime();
        contentStream.beginText();
        contentStream.setFont(font, FileProcessingConstant.EXAM_DATA_FONT_SIZE);
        contentStream.newLineAtOffset(FileProcessingConstant.INIT_X, 720);
        contentStream.showText("Exam: " + " " + exam.getTitle());
        contentStream.endText();
        contentStream.beginText();
        contentStream.setFont(font, FileProcessingConstant.EXAM_DATA_FONT_SIZE);
        contentStream.newLineAtOffset(FileProcessingConstant.INIT_X, 690);
        contentStream.showText("Exam Date: " + " " + examTime.getDayOfMonth() + " " + examTime.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ", " + examTime.getYear());
        contentStream.endText();
        contentStream.beginText();
        contentStream.setFont(font, FileProcessingConstant.EXAM_DATA_FONT_SIZE);
        contentStream.newLineAtOffset(FileProcessingConstant.INIT_X, 660);
        contentStream.showText("Exam Time: " + examTime.getHour() + ":" + examTime.getMinute());
        contentStream.endText();
    }

    /**
     * Adds a styled header rectangle and text in the PDF at the specified coordinates.
     *
     * @param contentStream
     * @param initX
     * @param initY
     * @param cellWidth
     * @param cellHeight
     * @throws IOException if any IO error occurs while writing to the PDF
     */
    private void addRowHeader(PDPageContentStream contentStream, int initX, int initY, int cellWidth, int cellHeight) throws IOException {
        log.info("Adding Header to the PDF");
        PDType1Font font = PDType1Font.HELVETICA;
        contentStream.addRect(initX, initY, FileProcessingConstant.SNO_CELL_WIDTH, cellHeight);
        contentStream.setNonStrokingColor(Color.LIGHT_GRAY);
        contentStream.fill();
        contentStream.addRect(initX, initY, FileProcessingConstant.SNO_CELL_WIDTH, cellHeight);
        contentStream.setNonStrokingColor(Color.BLACK);
        contentStream.stroke();
        contentStream.beginText();
        contentStream.setFont(font, FileProcessingConstant.HEADER_FONT_SIZE);
        contentStream.newLineAtOffset(initX + FileProcessingConstant.HEADER_CELL_PADDING_X, initY + FileProcessingConstant.HEADER_CELL_PADDING_Y);
        contentStream.showText(FileProcessingConstant.SNO_CELL);
        contentStream.endText();
        initX += FileProcessingConstant.X_INC;
        for (String header : headers) {
            contentStream.addRect(initX, initY, cellWidth, cellHeight);
            contentStream.setNonStrokingColor(Color.LIGHT_GRAY);
            contentStream.fill();
            contentStream.addRect(initX, initY, cellWidth, cellHeight);
            contentStream.setNonStrokingColor(Color.BLACK);
            contentStream.stroke();
            contentStream.beginText();
            contentStream.setFont(font, FileProcessingConstant.HEADER_FONT_SIZE);
            contentStream.newLineAtOffset(initX + FileProcessingConstant.HEADER_CELL_PADDING_X, initY + FileProcessingConstant.HEADER_CELL_PADDING_Y);
            contentStream.showText(header);
            contentStream.endText();
            initX += cellWidth;
        }
    }

    private void addLogo(PDPageContentStream contentStream, PDDocument document) throws IOException {
        PDImageXObject logo = PDImageXObject.createFromFile(imageUrl, document);
        contentStream.drawImage(logo, FileProcessingConstant.LOGO_X_COORDINATE, FileProcessingConstant.LOGO_Y_COORDINATE, FileProcessingConstant.LOGO_WIDTH, FileProcessingConstant.LOGO_HEIGHT);
    }


    @Override
    public byte[] generatePdf(List<CandidateResult> candidateResultList, Exam exam) {
        log.info("Generate Method invoked for Exam {}",exam.getTitle());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PDDocument document = new PDDocument();) {
            int resultIdx = 0;
            int totalRecords = candidateResultList.size();
            boolean isFirstPage = true;
            PDType1Font font = PDType1Font.HELVETICA;
            while (resultIdx < totalRecords) {
                PDPage page1 = new PDPage(PDRectangle.A4);
                document.addPage(page1);
                int pageHeight = (int) page1.getTrimBox().getHeight();
                PDPageContentStream contentStream = new PDPageContentStream(document, page1);
                contentStream.setStrokingColor(Color.DARK_GRAY);
                contentStream.setLineWidth(1);
                addLogo(contentStream,document);
                if (isFirstPage) {
                    addExamInfo(contentStream, exam);
                }
                int initX = FileProcessingConstant.INIT_X;
                int initY;
                int cellHeight = FileProcessingConstant.CELL_HEIGHT;
                int cellWidth = FileProcessingConstant.CELL_WIDTH;
                if (isFirstPage) {
                    initY = pageHeight - FileProcessingConstant.FRONT_PAGE_HEIGHT_MARGIN;
                } else {
                    initY = pageHeight - FileProcessingConstant.PAGE_HEIGHT_MARGIN;
                }
                int rowCount = (isFirstPage) ? FileProcessingConstant.NUMBER_OF_ROWS_FRONT_PAGE : FileProcessingConstant.NUMBER_OF_ROWS;
                addRowHeader(contentStream, initX, initY, cellWidth, cellHeight);
                contentStream.setNonStrokingColor(Color.darkGray);
                initY -= cellHeight;
                for (int i = 0; i < rowCount && resultIdx < totalRecords; i++) {
                    CandidateResult result = candidateResultList.get(resultIdx);
                    String[] rowData = {result.getCandidate().getName(), result.getCandidate().getEmail(), String.valueOf(result.getObtainedMarks()), result.getStatus().name()};
                    contentStream.addRect(initX, initY, FileProcessingConstant.SNO_CELL_WIDTH, cellHeight);
                    contentStream.beginText();
                    contentStream.setFont(font, FileProcessingConstant.DATA_FONT_SIZE);
                    contentStream.newLineAtOffset(initX + FileProcessingConstant.CELL_PADDING_X, initY + FileProcessingConstant.CELL_PADDING_Y);
                    contentStream.showText(String.valueOf(resultIdx+1));
                    contentStream.endText();
                    initX += FileProcessingConstant.X_INC;
                    for (String cellText : rowData) {
                        contentStream.addRect(initX, initY, cellWidth, cellHeight);
                        contentStream.beginText();
                        contentStream.setFont(font, FileProcessingConstant.DATA_FONT_SIZE);
                        contentStream.newLineAtOffset(initX + FileProcessingConstant.CELL_PADDING_X, initY + FileProcessingConstant.CELL_PADDING_Y);
                        contentStream.showText(cellText);
                        contentStream.endText();
                        initX += cellWidth;
                    }
                    initX = FileProcessingConstant.INIT_X;
                    initY -= cellHeight;
                    resultIdx++;
                }
                isFirstPage = false;
                contentStream.stroke();
                contentStream.close();
                document.save(out);
            }
        } catch (Exception e) {
            log.error("Error: {}", e.getMessage());
            throw new PDFFileException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return out.toByteArray();
    }
}

