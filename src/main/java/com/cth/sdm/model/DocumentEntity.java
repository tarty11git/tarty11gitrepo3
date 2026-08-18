package com.cth.sdm.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sdm_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "doc_id", nullable = false, unique = true, length = 20)
    private String docId; // e.g., P101, P201

    @Column(name = "app_code", nullable = false, length = 10)
    private String appCode; // 3-character app code e.g., SDM

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(name = "phase_number", nullable = false)
    private Integer phaseNumber;

    @Column(name = "phase_name", nullable = false, length = 100)
    private String phaseName;

    @Column(name = "deliverable_code", nullable = false, length = 20)
    private String deliverableCode;

    @Column(name = "version_number", nullable = false, length = 20)
    @Builder.Default
    private String versionNumber = "1.0";

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_type", length = 50)
    private String fileType;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String status = "PROCESSED"; // PROCESSED, PENDING_APPROVAL, APPROVED, REJECTED

    @Column(name = "uploader_username", nullable = false, length = 100)
    private String uploaderUsername;

    @Column(name = "approver_username", length = 100)
    private String approverUsername;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
