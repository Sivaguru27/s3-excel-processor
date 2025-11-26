package com.example.s3processor.service;

import java.io.File;

public interface S3Service {
    File downloadFile(String bucket, String key) throws Exception;
}
