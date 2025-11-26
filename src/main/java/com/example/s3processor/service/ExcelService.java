package com.example.s3processor.service;

import java.io.File;

public interface ExcelService {
    /**
     * Validates & processes the provided Excel file and returns a processed file (with a 'Status' column).
     */
    File validateAndProcess(File input) throws Exception;
}
