package com.cth.sdm.service;

import com.cth.sdm.model.ApprovalRequest;
import com.cth.sdm.model.AuditTrail;
import com.cth.sdm.model.DocumentEntity;
import com.cth.sdm.model.PhaseDeliverable;
import com.cth.sdm.repository.ApprovalRequestRepository;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.DocumentRepository;
import com.cth.sdm.repository.PhaseDeliverableRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final PhaseDeliverableRepository deliverableRepository;
    private final ApprovalRequestRepository approvalRepository;
    private final AuditTrailRepository auditTrailRepository;
    private final SystemConfigRepository configRepository;

    private static final String UPLOAD_DIR = "./uploaded_documents";

    public DocumentEntity processDocumentUpload(MultipartFile file, Integer phaseNumber, String deliverableCode, String customTitle, String customDescription, String uploaderUsername) throws IOException {
        String appCode = getConfigValue("DEFAULT_APP_CODE", "SDM");

        PhaseDeliverable deliverable = deliverableRepository.findByDeliverableCode(deliverableCode)
                .orElseGet(() -> PhaseDeliverable.builder()
                        .deliverableCode(deliverableCode != null ? deliverableCode : "P" + phaseNumber + "01")
                        .phaseNumber(phaseNumber)
                        .phaseName("Phase " + phaseNumber)
                        .deliverableTitle(customTitle != null ? customTitle : "Document Deliverable")
                        .defaultDescription(customDescription)
                        .build());

        String docTitle = (customTitle != null && !customTitle.isBlank()) ? customTitle : deliverable.getDeliverableTitle();
        String docDesc = (customDescription != null && !customDescription.isBlank()) ? customDescription : deliverable.getDefaultDescription();

        // Calculate docId (e.g. P101, P201, P202)
        String docId = deliverable.getDeliverableCode();

        // Check if document already exists to increment version
        Optional<DocumentEntity> existing = documentRepository.findByDocId(docId);
        String versionNumber = "1.0";
        if (existing.isPresent()) {
            double currentVer = Double.parseDouble(existing.get().getVersionNumber());
            versionNumber = String.format("%.1f", currentVer + 0.1);
        }

        // Save file physically
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String savedFileName = docId + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path targetPath = uploadPath.resolve(savedFileName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        DocumentEntity doc = existing.orElseGet(DocumentEntity::new);
        doc.setDocId(docId);
        doc.setAppCode(appCode);
        doc.setTitle(docTitle);
        doc.setDescription(docDesc);
        doc.setPhaseNumber(phaseNumber);
        doc.setPhaseName(deliverable.getPhaseName());
        doc.setDeliverableCode(deliverable.getDeliverableCode());
        doc.setVersionNumber(versionNumber);
        doc.setFileName(file.getOriginalFilename());
        doc.setFileType(getFileExtension(file.getOriginalFilename()));
        doc.setFilePath(targetPath.toString());
        doc.setStatus("PENDING_APPROVAL");
        doc.setUploaderUsername(uploaderUsername);

        DocumentEntity savedDoc = documentRepository.save(doc);

        // Create Maker-Checker Approval Request
        ApprovalRequest approval = ApprovalRequest.builder()
                .docId(docId)
                .appCode(appCode)
                .title(docTitle)
                .versionNumber(versionNumber)
                .makerUsername(uploaderUsername)
                .status("PENDING")
                .comments("Submitted for review by maker " + uploaderUsername)
                .build();
        approvalRepository.save(approval);

        // Audit Trail
        auditTrailRepository.save(AuditTrail.builder()
                .docId(docId)
                .actionType("DOCUMENT_UPLOAD")
                .performedBy(uploaderUsername)
                .details("Uploaded " + file.getOriginalFilename() + " for " + docTitle + " (Version " + versionNumber + ")")
                .build());

        return savedDoc;
    }

    public List<DocumentEntity> getAllDocuments() {
        return documentRepository.findAll();
    }

    public List<DocumentEntity> getDocumentsByPhase(Integer phase) {
        return documentRepository.findByPhaseNumber(phase);
    }

    public Optional<DocumentEntity> getDocumentByDocId(String docId) {
        return documentRepository.findByDocId(docId);
    }

    private String getConfigValue(String key, String defaultVal) {
        return configRepository.findById(key)
                .map(c -> c.getConfigValue())
                .orElse(defaultVal);
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) return "UNKNOWN";
        return filename.substring(filename.lastIndexOf('.') + 1).toUpperCase();
    }
}
