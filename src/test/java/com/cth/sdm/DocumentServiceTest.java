package com.cth.sdm;

import com.cth.sdm.model.DocumentEntity;
import com.cth.sdm.model.PhaseDeliverable;
import com.cth.sdm.repository.ApprovalRequestRepository;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.DocumentRepository;
import com.cth.sdm.repository.PhaseDeliverableRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import com.cth.sdm.service.DocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private PhaseDeliverableRepository deliverableRepository;

    @Mock
    private ApprovalRequestRepository approvalRepository;

    @Mock
    private AuditTrailRepository auditTrailRepository;

    @Mock
    private SystemConfigRepository configRepository;

    @InjectMocks
    private DocumentService documentService;

    @Test
    public void testProcessDocumentUploadNewDoc() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "charter.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "Sample Content".getBytes());

        PhaseDeliverable deliverable = PhaseDeliverable.builder()
                .deliverableCode("P101")
                .phaseNumber(1)
                .phaseName("Project Initiation")
                .deliverableTitle("Project Charter")
                .defaultDescription("Initial Charter")
                .build();

        when(deliverableRepository.findByDeliverableCode("P101")).thenReturn(Optional.of(deliverable));
        when(documentRepository.findByDocId("P101")).thenReturn(Optional.empty());
        when(documentRepository.save(any(DocumentEntity.class))).thenAnswer(i -> i.getArgument(0));

        DocumentEntity result = documentService.processDocumentUpload(file, 1, "P101", "Project Charter", "Initial Charter", "maker_user");

        assertNotNull(result);
        assertEquals("P101", result.getDocId());
        assertEquals("1.0", result.getVersionNumber());
        assertEquals("PENDING_APPROVAL", result.getStatus());
        verify(approvalRepository, times(1)).save(any());
        verify(auditTrailRepository, times(1)).save(any());
    }
}
