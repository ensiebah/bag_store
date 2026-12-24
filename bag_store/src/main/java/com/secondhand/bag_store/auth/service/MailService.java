package com.secondhand.bag_store.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String smtpUsername;

    public MailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromAddress,
            @Value("${spring.mail.username:}") String smtpUsername
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.smtpUsername = smtpUsername;
    }

    /**
     * Best-effort send. Deliberately never throws: an email failing to
     * send should never turn into a 500 for the user's register/forgot
     * -password request. If SMTP isn't configured yet (local dev with
     * no SMTP_USERNAME set), the email is just logged instead - handy
     * for testing the verification/reset flow without a real inbox.
     */
    public void send(String to, String subject, String body) {

        if (smtpUsername == null || smtpUsername.isBlank()) {

            log.warn(
                    "SMTP is not configured (SMTP_USERNAME is empty) - " +
                    "printing email instead of sending it.\nTO: {}\nSUBJECT: {}\nBODY:\n{}",
                    to, subject, body
            );

            return;
        }

        try {

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);

        } catch (Exception exception) {

            log.error("Failed to send email to {}: {}", to, exception.getMessage());
        }
    }
}
