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
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderWatcherService {

    private final DocumentRepository documentRepository;
    private final PhaseDeliverableRepository deliverableRepository;
    private final ApprovalRequestRepository approvalRepository;
    private final AuditTrailRepository auditTrailRepository;
    private final SystemConfigRepository configRepository;

    private static final String INGEST_DIR = "./ingest_folder";
    private static final String PROCESSED_DIR = "./ingest_folder/processed";

    @Scheduled(fixedDelay = 5000)
    public void scanFolder() {
        try {
            Path ingestPath = Paths.get(INGEST_DIR);
            if (!Files.exists(ingestPath)) {
                Files.createDirectories(ingestPath);
            }
            Path processedPath = Paths.get(PROCESSED_DIR);
            if (!Files.exists(processedPath)) {
                Files.createDirectories(processedPath);
            }

            File folder = ingestPath.toFile();
            File[] files = folder.listFiles((dir, name) -> !new File(dir, name).isDirectory());

            if (files != null && files.length > 0) {
                for (File file : files) {
                    processFile(file);
                }
            }
        } catch (Exception e) {
            log.error("Error running folder watcher ingest scan", e);
        }
    }

    private void processFile(File file) {
        try {
            String fileName = file.getName();
            log.info("Folder Watcher detected new file: {}", fileName);

            // Parse file handler details (e.g. P101_Project_Charter.docx or generic filename)
            String docId = extractDocId(fileName);
            int phaseNumber = extractPhaseNumber(docId);
            String appCode = configRepository.findById("DEFAULT_APP_CODE").map(c -> c.getConfigValue()).orElse("SDM");

            PhaseDeliverable deliverable = deliverableRepository.findByDeliverableCode(docId)
                    .orElseGet(() -> deliverableRepository.findByPhaseNumberOrderByDeliverableCodeAsc(phaseNumber)
                            .stream().findFirst()
                            .orElse(PhaseDeliverable.builder()
                                    .deliverableCode("P101")
                                    .phaseNumber(1)
                                    .phaseName("Phase 1")
                                    .deliverableTitle("Ingested Document")
                                    .build()));

            Optional<DocumentEntity> existing = documentRepository.findByDocId(deliverable.getDeliverableCode());
            String versionNumber = "1.0";
            if (existing.isPresent()) {
                double currentVer = Double.parseDouble(existing.get().getVersionNumber());
                versionNumber = String.format("%.1f", currentVer + 0.1);
            }

            Path targetFile = Paths.get(PROCESSED_DIR, System.currentTimeMillis() + "_" + fileName);
            Files.move(file.toPath(), targetFile, StandardCopyOption.REPLACE_EXISTING);

            DocumentEntity doc = existing.orElseGet(DocumentEntity::new);
            doc.setDocId(deliverable.getDeliverableCode());
            doc.setAppCode(appCode);
            doc.setTitle(deliverable.getDeliverableTitle());
            doc.setDescription(deliverable.getDefaultDescription());
            doc.setPhaseNumber(deliverable.getPhaseNumber());
            doc.setPhaseName(deliverable.getPhaseName());
            doc.setDeliverableCode(deliverable.getDeliverableCode());
            doc.setVersionNumber(versionNumber);
            doc.setFileName(fileName);
            doc.setFileType(getFileExtension(fileName));
            doc.setFilePath(targetFile.toString());
            doc.setStatus("PENDING_APPROVAL");
            doc.setUploaderUsername("SYSTEM_INGEST_HANDLER");

            documentRepository.save(doc);

            approvalRepository.save(ApprovalRequest.builder()
                    .docId(doc.getDocId())
                    .appCode(appCode)
                    .title(doc.getTitle())
                    .versionNumber(versionNumber)
                    .makerUsername("SYSTEM_INGEST_HANDLER")
                    .status("PENDING")
                    .comments("Automatically ingested via folder watcher handler")
                    .build());

            auditTrailRepository.save(AuditTrail.builder()
                    .docId(doc.getDocId())
                    .actionType("AUTO_INGEST")
                    .performedBy("FOLDER_WATCHER_HANDLER")
                    .details("Automatically picked up file " + fileName + " from folder watcher")
                    .build());

        } catch (Exception e) {
            log.error("Failed to process ingested file: " + file.getName(), e);
        }
    }

    private String extractDocId(String fileName) {
        if (fileName.matches("^P[1-7]0[1-5].*")) {
            return fileName.substring(0, 4);
        }
        return "P101";
    }

    private int extractPhaseNumber(String docId) {
        if (docId != null && docId.length() >= 2 && docId.startsWith("P")) {
            try {
                return Integer.parseInt(docId.substring(1, 2));
            } catch (Exception ignored) {}
        }
        return 1;
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) return "UNKNOWN";
        return filename.substring(filename.lastIndexOf('.') + 1).toUpperCase();
    }
}
