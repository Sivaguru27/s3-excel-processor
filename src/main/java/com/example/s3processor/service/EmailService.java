package com.example.s3processor.service;

import java.io.File;

public interface EmailService {
    void sendWithAttachment(String to, String subject, String body, File attachment) throws Exception;
    String getDefaultRecipient();
}
