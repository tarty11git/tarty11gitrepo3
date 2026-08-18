package com.cth.sdm.service;

import com.cth.sdm.model.ApprovalRequest;
import com.cth.sdm.model.AuditTrail;
import com.cth.sdm.model.DocumentEntity;
import com.cth.sdm.repository.ApprovalRequestRepository;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.DocumentRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final ApprovalRequestRepository approvalRepository;
    private final DocumentRepository documentRepository;
    private final AuditTrailRepository auditTrailRepository;
    private final SystemConfigRepository configRepository;

    public List<ApprovalRequest> getPendingApprovals() {
        return approvalRepository.findByStatus("PENDING");
    }

    public List<ApprovalRequest> getAllApprovals() {
        return approvalRepository.findAll();
    }

    public ApprovalRequest approveDocument(Long approvalId, String checkerUsername, String comments) {
        ApprovalRequest request = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new RuntimeException("Approval request not found"));

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new RuntimeException("Approval request already processed");
        }

        request.setStatus("APPROVED");
        request.setCheckerUsername(checkerUsername);
        request.setComments(comments);
        request.setReviewedAt(LocalDateTime.now());
        ApprovalRequest savedRequest = approvalRepository.save(request);

        // Update Document status
        documentRepository.findByDocId(request.getDocId()).ifPresent(doc -> {
            doc.setStatus("APPROVED");
            doc.setApproverUsername(checkerUsername);
            documentRepository.save(doc);
        });

        boolean notificationEnabled = isConfigEnabled("APPROVER_NOTIFICATION_ENABLED");

        auditTrailRepository.save(AuditTrail.builder()
                .docId(request.getDocId())
                .actionType("DOCUMENT_APPROVE")
                .performedBy(checkerUsername)
                .details("Approved document submission. Notification sent: " + notificationEnabled + ". Comments: " + comments)
                .build());

        return savedRequest;
    }

    public ApprovalRequest rejectDocument(Long approvalId, String checkerUsername, String comments) {
        ApprovalRequest request = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new RuntimeException("Approval request not found"));

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new RuntimeException("Approval request already processed");
        }

        request.setStatus("REJECTED");
        request.setCheckerUsername(checkerUsername);
        request.setComments(comments);
        request.setReviewedAt(LocalDateTime.now());
        ApprovalRequest savedRequest = approvalRepository.save(request);

        // Update Document status
        documentRepository.findByDocId(request.getDocId()).ifPresent(doc -> {
            doc.setStatus("REJECTED");
            doc.setApproverUsername(checkerUsername);
            documentRepository.save(doc);
        });

        auditTrailRepository.save(AuditTrail.builder()
                .docId(request.getDocId())
                .actionType("DOCUMENT_REJECT")
                .performedBy(checkerUsername)
                .details("Rejected document submission. Comments: " + comments)
                .build());

        return savedRequest;
    }

    private boolean isConfigEnabled(String key) {
        return configRepository.findById(key)
                .map(c -> Boolean.parseBoolean(c.getConfigValue()))
                .orElse(false);
    }
}
