package com.cth.sdm.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sdm_phase_deliverables")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhaseDeliverable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phase_number", nullable = false)
    private Integer phaseNumber;

    @Column(name = "phase_name", nullable = false, length = 100)
    private String phaseName;

    @Column(name = "deliverable_code", nullable = false, unique = true, length = 20)
    private String deliverableCode;

    @Column(name = "deliverable_title", nullable = false, length = 255)
    private String deliverableTitle;

    @Column(name = "default_description", length = 1000)
    private String defaultDescription;
}
