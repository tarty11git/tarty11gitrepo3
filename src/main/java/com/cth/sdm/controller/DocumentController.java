package com.cth.sdm.controller;

import com.cth.sdm.model.DocumentEntity;
import com.cth.sdm.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
@Tag(name = "Document Management API", description = "Endpoints for uploading, searching, viewing and downloading SDLC deliverables")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping
    @Operation(summary = "Get all uploaded deliverables across phases")
    public ResponseEntity<List<DocumentEntity>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @GetMapping("/phase/{phaseNumber}")
    @Operation(summary = "Get documents by phase number (1 through 7)")
    public ResponseEntity<List<DocumentEntity>> getDocumentsByPhase(@PathVariable Integer phaseNumber) {
        return ResponseEntity.ok(documentService.getDocumentsByPhase(phaseNumber));
    }

    @GetMapping("/{docId}")
    @Operation(summary = "Get document details by doc ID (e.g. P101, P201)")
    public ResponseEntity<DocumentEntity> getDocumentByDocId(@PathVariable String docId) {
        return documentService.getDocumentByDocId(docId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload any document (Excel, Word, PowerPoint, XML, PDF) tagged with phase and deliverable code")
    public ResponseEntity<DocumentEntity> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("phaseNumber") Integer phaseNumber,
            @RequestParam("deliverableCode") String deliverableCode,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "uploaderUsername", defaultValue = "maker_user") String uploaderUsername
    ) throws IOException {
        DocumentEntity uploaded = documentService.processDocumentUpload(file, phaseNumber, deliverableCode, title, description, uploaderUsername);
        return ResponseEntity.ok(uploaded);
    }

    @GetMapping("/download/{docId}")
    @Operation(summary = "Download file content by document ID")
    public ResponseEntity<Resource> downloadDocument(@PathVariable String docId) {
        DocumentEntity doc = documentService.getDocumentByDocId(docId)
                .orElseThrow(() -> new RuntimeException("Document not found: " + docId));

        File file = new File(doc.getFilePath());
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
