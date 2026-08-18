package com.cth.sdm;

import com.cth.sdm.model.ApprovalRequest;
import com.cth.sdm.repository.ApprovalRequestRepository;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.DocumentRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import com.cth.sdm.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkflowServiceTest {

    @Mock
    private ApprovalRequestRepository approvalRepository;

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private AuditTrailRepository auditTrailRepository;

    @Mock
    private SystemConfigRepository configRepository;

    @InjectMocks
    private WorkflowService workflowService;

    @Test
    public void testApproveDocumentSuccess() {
        ApprovalRequest request = ApprovalRequest.builder()
                .id(1L)
                .docId("P101")
                .status("PENDING")
                .makerUsername("maker1")
                .build();

        when(approvalRepository.findById(1L)).thenReturn(Optional.of(request));
        when(approvalRepository.save(any(ApprovalRequest.class))).thenAnswer(i -> i.getArgument(0));

        ApprovalRequest result = workflowService.approveDocument(1L, "checker1", "Looks good");

        assertNotNull(result);
        assertEquals("APPROVED", result.getStatus());
        assertEquals("checker1", result.getCheckerUsername());
    }
}
