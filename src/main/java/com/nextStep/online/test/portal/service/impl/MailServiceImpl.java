package com.nextStep.online.test.portal.service.impl;

import com.nextStep.online.test.portal.constant.AppConstant;
import com.nextStep.online.test.portal.constant.MailConstant;
import com.nextStep.online.test.portal.entity.Candidate;
import com.nextStep.online.test.portal.entity.EmailVerificationToken;
import com.nextStep.online.test.portal.entity.Exam;
import com.nextStep.online.test.portal.enums.VerificationTokenStatus;
import com.nextStep.online.test.portal.exception.EmailAddressException;
import com.nextStep.online.test.portal.repository.EmailVerificationTokenRepository;
import com.nextStep.online.test.portal.repository.ExamRepository;
import com.nextStep.online.test.portal.service.MailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class MailServiceImpl implements MailService {

    private final JavaMailSender javaMailSender;
    private final ExamRepository examRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final ObjectProvider<MailService> objectProvider;
    private final SpringTemplateEngine templateEngine;
    @Value("${email.verification.link}")
    private String emailVerificationLink;
    @Value("${exam.login.url}")
    private String examLoginLink;
    @Value("${nextstep.logo}")
    private String logoPath;
    @Value("${spring.mail.username}")
    private String from;


    public MailServiceImpl(JavaMailSender javaMailSender, ExamRepository examRepository, EmailVerificationTokenRepository emailVerificationTokenRepository, ObjectProvider<MailService> objectProvider, ObjectProvider<MailService> objectProvider1, SpringTemplateEngine templateEngine) {
        this.javaMailSender = javaMailSender;
        this.examRepository = examRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.objectProvider = objectProvider1;
        this.templateEngine = templateEngine;
    }

    private void sendVerificationLink(String token, String to) throws MessagingException, UnsupportedEncodingException {
        String subject = MailConstant.MAIL_VERIFICATION_SUBJECT;
        Context context = new Context();
        String link = String.format(emailVerificationLink, token);
        context.setVariable(MailConstant.VERIFICATION_LINK, link);
        String htmlContent = templateEngine.process(MailConstant.EMAIL_VERIFICATION_TEMPLATE, context);
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, MailConstant.TEXT_FORMAT);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        FileSystemResource res = new FileSystemResource(new File(logoPath));
        helper.addInline(MailConstant.LOGO, res);
        helper.setFrom(from, MailConstant.NEXTSTEP);
        javaMailSender.send(message);
    }

    /**
     * Sends an authentication link to the user's email address
     *
     * @param to the recipients email address
     */
    @Override
    @Async
    public void sendAuthLink(String to) {
        log.info("Authentication Link Sent Functionality Starts for Email {}", to);
        try {
            UUID token = UUID.randomUUID();
            EmailVerificationToken emailVerificationToken = null;
            Optional<EmailVerificationToken> optionalEmailNotification = emailVerificationTokenRepository.findByEmail(to);
            if (optionalEmailNotification.isPresent()) {
                emailVerificationToken = optionalEmailNotification.get();
                emailVerificationToken.setToken(token.toString());
                emailVerificationToken.setUpdatedAt(LocalDateTime.now());
                emailVerificationToken.setTokenStatus(VerificationTokenStatus.SENT);
            } else {
                emailVerificationToken = new EmailVerificationToken(to, token.toString(), VerificationTokenStatus.SENT);
            }
            sendVerificationLink(token.toString(), to);
            emailVerificationTokenRepository.save(emailVerificationToken);
        } catch (Exception e) {
            log.error("Error: {}, Candidate Email: {}", e.getMessage(), to);
        }
        log.info("Authentication Link Sent Functionality Ends for Email {}", to);
    }

    /**
     * Sends scheduled exam reminders to candidates whose exams are starting
     * Either in 1 day or 3 days from the current date.
     */
    @Scheduled(cron = AppConstant.SCHEDULED_MAIL_TIME)
    @Override
    public void sendScheduledExamReminder() {
        log.debug("Exam Reminder Scheduler Started At {}", LocalDateTime.now());
        LocalDateTime today = LocalDateTime.now();
        LocalDateTime threeDayStart = LocalDateTime.now().plusDays(AppConstant.EXAM_NOTIFICATION_THREE_DAYS);
        LocalDateTime threeDayEnd = today.plusDays(AppConstant.EXAM_NOTIFICATION_THREE_DAYS);
        LocalDateTime oneDayStart = today.plusDays(AppConstant.EXAM_NOTIFICATION_ONE_DAY);
        LocalDateTime oneDayEnd = today.plusDays(AppConstant.EXAM_NOTIFICATION_ONE_DAY);
        for (Exam exam : examRepository.findByExamByStartTime(threeDayStart, threeDayEnd)) {
            objectProvider.getObject().sendExamInfo(exam, exam.getCandidateList());
        }
        for (Exam exam : examRepository.findByExamByStartTime(oneDayStart, oneDayEnd)) {
            objectProvider.getObject().sendExamInfo(exam, exam.getCandidateList());
        }
        log.debug("Scheduled Exam Reminder Ended At {}", LocalDateTime.now());
    }

    /**
     * Sends detailed exam information emails to all candidates.
     *
     * @param exam          the exam whose details are to be sent
     * @param candidateList the list of candidates who should receive the email
     */
    @Async
    @Override
    public void sendExamInfo(Exam exam, List<Candidate> candidateList) {
        try {
            String subject = String.format(MailConstant.EXAM_SCHEDULED_MAIL_SUBJECT, exam.getTitle());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(MailConstant.TIME_FORMAT);
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, MailConstant.TEXT_FORMAT);
            Context context = new Context();
            context.setVariable(MailConstant.EXAM_NAME, exam.getTitle());
            LocalDate examDate = exam.getStartTime().toLocalDate();
            context.setVariable(MailConstant.EXAM_DATE, examDate.getDayOfMonth() + " " + examDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ", " + examDate.getYear() + ".");
            context.setVariable(MailConstant.EXAM_TIME, exam.getStartTime().toLocalTime().format(formatter));
            context.setVariable(MailConstant.DURATION, exam.getTimeInMinutes());
            context.setVariable(MailConstant.EXAM_KEY, exam.getExamKey());
            context.setVariable(MailConstant.EXAM_LINK, examLoginLink);
            String htmlContent = templateEngine.process(MailConstant.EXAM_INFO_TEMPLATE, context);
            InternetAddress[] candidateEmailList = candidateList.stream().map(candidate -> {
                try {
                    return new InternetAddress(candidate.getEmail());
                } catch (AddressException e) {
                    log.error("Error:{}, EmailId:{}", e.getMessage(), candidate);
                    throw new EmailAddressException(HttpStatus.BAD_REQUEST, e.getMessage());
                }
            }).toArray(InternetAddress[]::new);
            helper.setTo(candidateEmailList);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            FileSystemResource res = new FileSystemResource(new File(logoPath));
            helper.addInline(MailConstant.LOGO, res);
            helper.setFrom(from, MailConstant.NEXTSTEP);
            javaMailSender.send(message);
        } catch (Exception e) {
            log.error("Error: {}, Candidate List:{}", e.getMessage(), candidateList);
        }
    }
}
