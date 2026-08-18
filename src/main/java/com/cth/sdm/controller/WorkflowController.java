package com.cth.sdm.controller;

import com.cth.sdm.model.ApprovalRequest;
import com.cth.sdm.model.SystemConfig;
import com.cth.sdm.repository.SystemConfigRepository;
import com.cth.sdm.service.ReportService;
import com.cth.sdm.service.TemplateSyncService;
import com.cth.sdm.service.WorkflowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflow")
@CrossOrigin(origins = "*")
@Tag(name = "Workflow & Report API", description = "Maker-checker approval workflow, online report viewer, PDF/Excel export and template sync")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowService workflowService;
    private final ReportService reportService;
    private final TemplateSyncService templateSyncService;
    private final SystemConfigRepository configRepository;

    @GetMapping("/approvals/pending")
    @Operation(summary = "Get pending document approvals queue for checker")
    public ResponseEntity<List<ApprovalRequest>> getPendingApprovals() {
        return ResponseEntity.ok(workflowService.getPendingApprovals());
    }

    @GetMapping("/approvals/all")
    @Operation(summary = "Get all approval history")
    public ResponseEntity<List<ApprovalRequest>> getAllApprovals() {
        return ResponseEntity.ok(workflowService.getAllApprovals());
    }

    @PostMapping("/approvals/{id}/approve")
    @Operation(summary = "Checker approves document submission")
    public ResponseEntity<ApprovalRequest> approveDocument(
            @PathVariable Long id,
            @RequestParam(defaultValue = "checker_user") String checkerUsername,
            @RequestBody(required = false) Map<String, String> body
    ) {
        String comments = body != null ? body.getOrDefault("comments", "Approved") : "Approved";
        return ResponseEntity.ok(workflowService.approveDocument(id, checkerUsername, comments));
    }

    @PostMapping("/approvals/{id}/reject")
    @Operation(summary = "Checker rejects document submission")
    public ResponseEntity<ApprovalRequest> rejectDocument(
            @PathVariable Long id,
            @RequestParam(defaultValue = "checker_user") String checkerUsername,
            @RequestBody(required = false) Map<String, String> body
    ) {
        String comments = body != null ? body.getOrDefault("comments", "Rejected") : "Rejected";
        return ResponseEntity.ok(workflowService.rejectDocument(id, checkerUsername, comments));
    }

    @GetMapping("/reports/online")
    @Operation(summary = "View approval status report online in JSON format")
    public ResponseEntity<List<ApprovalRequest>> getOnlineReport() {
        return ResponseEntity.ok(reportService.getReportData());
    }

    @GetMapping("/reports/pdf")
    @Operation(summary = "Download PDF approval status report")
    public ResponseEntity<byte[]> downloadPdfReport() throws Exception {
        byte[] pdf = reportService.generatePdfReport();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Approval_Status_Report.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/reports/excel")
    @Operation(summary = "Download Excel approval status report")
    public ResponseEntity<byte[]> downloadExcelReport() throws IOException {
        byte[] excel = reportService.generateExcelReport();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Approval_Status_Report.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excel);
    }

    @GetMapping("/templates/excel")
    @Operation(summary = "Download standard Excel template for direct online updates")
    public ResponseEntity<byte[]> downloadTemplate(
            @RequestParam(defaultValue = "P101") String docId,
            @RequestParam(defaultValue = "Project Charter") String title
    ) throws IOException {
        byte[] template = templateSyncService.generateStandardExcelTemplate(docId, title);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + docId + "_Template.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(template);
    }

    @PostMapping("/templates/sync-online")
    @Operation(summary = "Upload Excel form template and direct online update portal")
    public ResponseEntity<Map<String, Object>> syncTemplateOnline(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "admin") String username
    ) throws IOException {
        return ResponseEntity.ok(templateSyncService.parseAndUpdateOnlinePortal(file, username));
    }

    @GetMapping("/configs")
    @Operation(summary = "Get all configurable system settings")
    public ResponseEntity<List<SystemConfig>> getSystemConfigs() {
        return ResponseEntity.ok(configRepository.findAll());
    }

    @PostMapping("/configs")
    @Operation(summary = "Update system setting toggle or configuration")
    public ResponseEntity<SystemConfig> updateSystemConfig(@RequestBody SystemConfig config) {
        return ResponseEntity.ok(configRepository.save(config));
    }
}
