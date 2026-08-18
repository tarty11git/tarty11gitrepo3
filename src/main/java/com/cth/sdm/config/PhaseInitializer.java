package com.cth.sdm.config;

import com.cth.sdm.model.PhaseDeliverable;
import com.cth.sdm.repository.PhaseDeliverableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PhaseInitializer implements CommandLineRunner {

    private final PhaseDeliverableRepository deliverableRepository;

    @Override
    public void run(String... args) {
        if (deliverableRepository.count() == 0) {
            List<PhaseDeliverable> deliverables = List.of(
                // Phase 1: Project Initiation
                deliverable("P101", 1, "Project Initiation", "Project Charter", "Defines initial scope, objectives and participants"),
                deliverable("P102", 1, "Project Initiation", "Stakeholder Register", "Identifies project stakeholders and contact matrices"),
                deliverable("P103", 1, "Project Initiation", "Project Management Plan", "Overall roadmap and governance guidelines"),
                deliverable("P104", 1, "Project Initiation", "Initial Risk Assessment", "Preliminary identification of project risks"),
                deliverable("P105", 1, "Project Initiation", "Project Kickoff Presentation", "Deck used for project initiation kickoff"),

                // Phase 2: Requirements Analysis
                deliverable("P201", 2, "Requirements Analysis", "Software Requirement Specification SRS", "Comprehensive functional and non-functional requirements"),
                deliverable("P202", 2, "Requirements Analysis", "Use Case Specification", "Detailed use case scenarios and actor flows"),
                deliverable("P203", 2, "Requirements Analysis", "User Story Documents", "Agile user stories and acceptance criteria"),
                deliverable("P204", 2, "Requirements Analysis", "Requirement Traceability Matrix RTM", "Mapping requirements to test cases"),
                deliverable("P205", 2, "Requirements Analysis", "Business Process Flow Diagram", "Visual process mapping diagrams"),

                // Phase 3: Architecture & Design
                deliverable("P301", 3, "Architecture & Design", "System Architecture Document", "High-level component, network and software architecture"),
                deliverable("P302", 3, "Architecture & Design", "High Level Design HLD", "System modules and data flow designs"),
                deliverable("P303", 3, "Architecture & Design", "Low Level Design LLD", "Detailed class diagrams and sequence flows"),
                deliverable("P304", 3, "Architecture & Design", "Database Schema Design", "ERD and table schema specification"),
                deliverable("P305", 3, "Architecture & Design", "API Specification", "REST API endpoints and data models"),

                // Phase 4: Development & Coding
                deliverable("P401", 4, "Development & Coding", "Source Code Repository Structure", "Git branch guidelines and repo organization"),
                deliverable("P402", 4, "Development & Coding", "Coding Standards Guidelines", "Language standards and linter rules"),
                deliverable("P403", 4, "Development & Coding", "Unit Test Cases & Results", "Unit test reports and code coverage metrics"),
                deliverable("P404", 4, "Development & Coding", "Code Review Documentation", "Peer code review sign-off and findings"),
                deliverable("P405", 4, "Development & Coding", "Build & Deployment Scripts", "Build configuration and automated CI/CD scripts"),

                // Phase 5: Testing & QA
                deliverable("P501", 5, "Testing & QA", "Test Strategy Plan", "System testing approach and QA criteria"),
                deliverable("P502", 5, "Testing & QA", "Test Cases & Scripts", "System and regression test scripts"),
                deliverable("P503", 5, "Testing & QA", "Defect Tracking Report", "Defect log and resolution metrics"),
                deliverable("P504", 5, "Testing & QA", "User Acceptance Testing UAT Sign-off", "Business stakeholder sign-off document"),
                deliverable("P505", 5, "Testing & QA", "Performance & Security Test Report", "Load testing and vulnerability scan results"),

                // Phase 6: Deployment & Release
                deliverable("P601", 6, "Deployment & Release", "Deployment Plan & Checklist", "Production cutover steps and roll-out plan"),
                deliverable("P602", 6, "Deployment & Release", "Release Notes", "Summary of features and fixes in current release"),
                deliverable("P603", 6, "Deployment & Release", "Operational Handover Document", "Handover to Operations and IT support"),
                deliverable("P604", 6, "Deployment & Release", "Disaster Recovery & Rollback Plan", "Rollback procedure and DR strategy"),
                deliverable("P605", 6, "Deployment & Release", "System Admin Guide", "System configuration and maintenance guide"),

                // Phase 7: Post-Implementation & Maintenance
                deliverable("P701", 7, "Post-Implementation & Maintenance", "Post Implementation Review PIR", "Lessons learned and post-launch evaluation"),
                deliverable("P702", 7, "Post-Implementation & Maintenance", "User Training Manual", "End-user user guide and training materials"),
                deliverable("P703", 7, "Post-Implementation & Maintenance", "System Support Maintenance Guide", "Tier 1-3 support escalation procedures"),
                deliverable("P704", 7, "Post-Implementation & Maintenance", "SLA & Maintenance Agreement", "Service level agreements and operational targets"),
                deliverable("P705", 7, "Post-Implementation & Maintenance", "Enhancement Request Log", "Backlog of future enhancement requests")
            );

            deliverableRepository.saveAll(deliverables);
        }
    }

    private PhaseDeliverable deliverable(String code, int phase, String phaseName, String title, String desc) {
        return PhaseDeliverable.builder()
                .deliverableCode(code)
                .phaseNumber(phase)
                .phaseName(phaseName)
                .deliverableTitle(title)
                .defaultDescription(desc)
                .build();
    }
}
