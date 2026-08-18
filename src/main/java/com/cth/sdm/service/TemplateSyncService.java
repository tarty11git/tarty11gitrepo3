package com.cth.sdm.service;

import com.cth.sdm.model.AuditTrail;
import com.cth.sdm.model.DocumentEntity;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TemplateSyncService {

    private final DocumentRepository documentRepository;
    private final AuditTrailRepository auditTrailRepository;

    public byte[] generateStandardExcelTemplate(String docId, String title) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Template Form");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Document ID");
            headerRow.createCell(1).setCellValue("Title");
            headerRow.createCell(2).setCellValue("Field Name");
            headerRow.createCell(3).setCellValue("Field Value");

            Row row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(docId != null ? docId : "P101");
            row1.createCell(1).setCellValue(title != null ? title : "Project Charter");
            row1.createCell(2).setCellValue("Executive Summary");
            row1.createCell(3).setCellValue("Enter summary description here...");

            Row row2 = sheet.createRow(2);
            row2.createCell(0).setCellValue(docId != null ? docId : "P101");
            row2.createCell(1).setCellValue(title != null ? title : "Project Charter");
            row2.createCell(2).setCellValue("Project Scope");
            row2.createCell(3).setCellValue("Enter detailed scope here...");

            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public Map<String, Object> parseAndUpdateOnlinePortal(MultipartFile file, String username) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try (InputStream inputStream = file.getInputStream(); Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet.getPhysicalNumberOfRows() < 2) {
                throw new RuntimeException("Invalid template format");
            }

            Row sampleRow = sheet.getRow(1);
            String docId = sampleRow.getCell(0).getStringCellValue();
            String title = sampleRow.getCell(1).getStringCellValue();

            StringBuilder updatedContent = new StringBuilder();
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row r = sheet.getRow(i);
                if (r != null && r.getCell(2) != null && r.getCell(3) != null) {
                    updatedContent.append(r.getCell(2).getStringCellValue())
                            .append(": ")
                            .append(r.getCell(3).getStringCellValue())
                            .append(" | ");
                }
            }

            documentRepository.findByDocId(docId).ifPresent(doc -> {
                doc.setDescription(updatedContent.toString());
                documentRepository.save(doc);
            });

            auditTrailRepository.save(AuditTrail.builder()
                    .docId(docId)
                    .actionType("DIRECT_TEMPLATE_ONLINE_UPDATE")
                    .performedBy(username)
                    .details("Direct online update synced from uploaded template: " + title)
                    .build());

            result.put("status", "SUCCESS");
            result.put("docId", docId);
            result.put("title", title);
            result.put("syncedContent", updatedContent.toString());
            return result;
        }
    }
}
