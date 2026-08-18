package com.cth.sdm.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sdm_audit_trail")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditTrail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "doc_id", length = 20)
    private String docId;

    @Column(name = "action_type", nullable = false, length = 100)
    private String actionType; // UPLOAD, APPROVE, REJECT, UPDATE_CONFIG, LOGIN

    @Column(name = "performed_by", nullable = false, length = 100)
    private String performedBy;

    @Column(length = 1000)
    private String details;

    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        this.timestamp = LocalDateTime.now();
    }
}
