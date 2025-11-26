package com.example.s3processor.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.regex.Pattern;

@Service
public class ExcelServiceImpl implements ExcelService {

    // Simple email regex
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    @Override
    public File validateAndProcess(File input) throws Exception {
        try (FileInputStream fis = new FileInputStream(input);
             Workbook wb = new XSSFWorkbook(fis)) {

            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new IllegalArgumentException("No sheets in workbook");

            Row header = sheet.getRow(0);
            int lastCell = header.getLastCellNum();
            // Add "Status" column at end
            Cell statusHeader = header.createCell(lastCell);
            statusHeader.setCellValue("Status");

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                StringBuilder sb = new StringBuilder();
                boolean ok = true;

                // Example: assume columns: Name(0), Email(1), Salary(2)
                Cell nameCell = row.getCell(0);
                Cell emailCell = row.getCell(1);

                String name = getCellString(nameCell);
                String email = getCellString(emailCell);

                if (name == null || name.isBlank()) {
                    sb.append("Name missing; ");
                    ok = false;
                }
                if (email == null || !EMAIL.matcher(email).matches()) {
                    sb.append("Invalid email; ");
                    ok = false;
                }

                Cell statusCell = row.createCell(lastCell);
                if (ok) {
                    statusCell.setCellValue("OK");
                } else {
                    statusCell.setCellValue(sb.toString());
                }
            }

            File output = File.createTempFile("processed-", ".xlsx");
            try (FileOutputStream fos = new FileOutputStream(output)) {
                wb.write(fos);
            }
            return output;
        }
    }

    private String getCellString(Cell c) {
        if (c == null) return null;
        if (c.getCellType() == CellType.STRING) return c.getStringCellValue();
        if (c.getCellType() == CellType.NUMERIC) return String.valueOf(c.getNumericCellValue());
        return c.toString();
    }
}
