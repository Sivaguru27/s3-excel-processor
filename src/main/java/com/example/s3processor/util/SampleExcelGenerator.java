package com.example.s3processor.util;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;

import java.io.File;
import java.io.FileOutputStream;

public class SampleExcelGenerator {
    public static void main(String[] args) throws Exception {
        var wb = new XSSFWorkbook();
        Sheet s = wb.createSheet("data");
        Row h = s.createRow(0);
        h.createCell(0).setCellValue("Name");
        h.createCell(1).setCellValue("Email");
        h.createCell(2).setCellValue("Salary");

        Row r = s.createRow(1);
        r.createCell(0).setCellValue("John Doe");
        r.createCell(1).setCellValue("john@example.com");
        r.createCell(2).setCellValue(50000);

        File out = new File("sample.xlsx");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            wb.write(fos);
        }
        wb.close();
        System.out.println("sample.xlsx created");
    }
}
