package com.example.s3processor.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final String defaultRecipient;
    private final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    public EmailServiceImpl(JavaMailSender mailSender, @Value("${app.notify.default:}") String defaultRecipient) {
        this.mailSender = mailSender;
        this.defaultRecipient = defaultRecipient;
    }

    @Override
    public void sendWithAttachment(String to, String subject, String body, File attachment) throws Exception {
        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(msg, true);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body);
        FileSystemResource fr = new FileSystemResource(attachment);
        helper.addAttachment(attachment.getName(), fr);
        mailSender.send(msg);
        logger.info("Email sent to {} with attachment {}", to, attachment.getName());
    }

    @Override
    public String getDefaultRecipient() {
        return defaultRecipient;
    }
}
