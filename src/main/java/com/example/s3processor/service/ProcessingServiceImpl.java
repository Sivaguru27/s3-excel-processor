package com.example.s3processor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class ProcessingServiceImpl implements ProcessingService {

    private final S3Service s3Service;
    private final ExcelService excelService;
    private final EmailService emailService;
    private final Logger logger = LoggerFactory.getLogger(ProcessingServiceImpl.class);

    public ProcessingServiceImpl(S3Service s3Service, ExcelService excelService, EmailService emailService) {
        this.s3Service = s3Service;
        this.excelService = excelService;
        this.emailService = emailService;
    }

    @Override
    public void processFileFromS3(String bucket, String key, String notifyEmail) {
        try {
            logger.info("Starting processing for s3://{}/{}", bucket, key);
            File local = s3Service.downloadFile(bucket, key);
            File processed = excelService.validateAndProcess(local);
            String recipient = notifyEmail != null ? notifyEmail : emailService.getDefaultRecipient();
            emailService.sendWithAttachment(recipient, "Processed Excel: " + key, "Please find attached processed file.", processed);
            logger.info("Processing completed and email sent to {}", recipient);
            // cleanup
            local.delete();
            processed.delete();
        } catch (Exception e) {
            logger.error("Error processing file from S3: ", e);
            // In production, you'd push this to a DLQ or monitoring system
        }
    }
}
