package com.example.s3processor.service;

public interface ProcessingService {
    void processFileFromS3(String bucket, String key, String notifyEmail);
}
