package com.example.s3processor.controller;

import com.example.s3processor.service.ProcessingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/webhook")
public class S3WebhookController {

    private final ProcessingService processingService;

    public S3WebhookController(ProcessingService processingService) {
        this.processingService = processingService;
    }

    /**
     * Endpoint to receive a webhook when a file is uploaded to S3.
     * Expected payload:
     * {
     *   "bucket": "your-bucket-name",
     *   "key": "path/to/file.xlsx",
     *   "notifyEmail": "recipient@example.com" // optional; default in config
     * }
     */
    @PostMapping("/s3")
    public ResponseEntity<?> handleS3Event(@RequestBody Map<String, String> payload) {
        String bucket = payload.get("bucket");
        String key = payload.get("key");
        String notifyEmail = payload.get("notifyEmail");
        if (bucket == null || key == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "bucket and key are required"));
        }
        processingService.processFileFromS3(bucket, key, notifyEmail);
        return ResponseEntity.accepted().body(Map.of("status", "processing_started"));
    }
}
