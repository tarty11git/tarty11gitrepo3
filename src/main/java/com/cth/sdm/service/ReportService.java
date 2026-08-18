package com.cth.sdm.service;

import com.cth.sdm.model.ApprovalRequest;
import com.cth.sdm.repository.ApprovalRequestRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.awt.Color;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ApprovalRequestRepository approvalRepository;

    public List<ApprovalRequest> getReportData() {
        return approvalRepository.findAll();
    }

    public byte[] generatePdfReport() throws DocumentException {
        List<ApprovalRequest> requests = approvalRepository.findAll();

        Document document = new Document(PageSize.A4.rotate());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);

        document.open();

        com.lowagie.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLUE);
        Paragraph title = new Paragraph("Software Development Document Environment - Approval Status Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 1.2f, 3.0f, 1.2f, 1.8f, 1.8f, 1.5f});

        String[] headers = {"Doc ID", "App Code", "Document Title", "Version", "Maker", "Approver / Checker", "Status"};
        com.lowagie.text.Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);

        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(Color.DARK_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(8);
            table.addCell(cell);
        }

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        com.lowagie.text.Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

        for (ApprovalRequest req : requests) {
            table.addCell(new Phrase(req.getDocId(), bodyFont));
            table.addCell(new Phrase(req.getAppCode(), bodyFont));
            table.addCell(new Phrase(req.getTitle(), bodyFont));
            table.addCell(new Phrase(req.getVersionNumber(), bodyFont));
            table.addCell(new Phrase(req.getMakerUsername(), bodyFont));
            table.addCell(new Phrase(req.getCheckerUsername() != null ? req.getCheckerUsername() : "N/A", bodyFont));
            table.addCell(new Phrase(req.getStatus(), bodyFont));
        }

        document.add(table);
        document.close();

        return out.toByteArray();
    }

    public byte[] generateExcelReport() throws IOException {
        List<ApprovalRequest> requests = approvalRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Approval Status Report");

            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Doc ID", "App Code", "Title", "Version", "Maker", "Checker / Approver", "Status", "Comments", "Created At"};

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (ApprovalRequest req : requests) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(req.getId());
                row.createCell(1).setCellValue(req.getDocId());
                row.createCell(2).setCellValue(req.getAppCode());
                row.createCell(3).setCellValue(req.getTitle());
                row.createCell(4).setCellValue(req.getVersionNumber());
                row.createCell(5).setCellValue(req.getMakerUsername());
                row.createCell(6).setCellValue(req.getCheckerUsername() != null ? req.getCheckerUsername() : "N/A");
                row.createCell(7).setCellValue(req.getStatus());
                row.createCell(8).setCellValue(req.getComments() != null ? req.getComments() : "");
                row.createCell(9).setCellValue(req.getCreatedAt() != null ? req.getCreatedAt().toString() : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}
