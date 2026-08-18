# Functional Specification Document
## Application: Software Development Document Environment (`com.cth.sdm`)

---

### 1. Executive Overview & System Objective
The **Software Development Document Environment** is an enterprise-grade document governance, lifecycle management, and decision-support web application designed to track software development deliverables across seven (7) standardized Software Development Life Cycle (SDLC) phases.

The environment enforces **Maker-Checker double authorization**, configurable multi-database connectivity (Oracle 19c/21c default, PostgreSQL, MS SQL Server), automated folder watcher ingestion, Windows Active Directory LDAP authentication, direct template form online updates, real-time reporting (PDF/Excel), and local **Artificial Intelligence Retrieval-Augmented Generation (AI RAG)** driven by Ollama (`llama3.2:latest` & `nomic-embed-text`), Docling document parsing, and FAISS vector indices.

---

### 2. Standard 7-Phase SDLC Deliverable Matrix & Document ID Hierarchy

Each set of document submissions across the 7 phases is tagged with a configurable 3-character application code (Default: `SDM`) and an automatically incrementing Document ID:

| Phase # | Phase Name | Deliverable Code | Deliverable Title |
| :--- | :--- | :--- | :--- |
| **Phase 1** | Project Initiation | **P101** | Project Charter |
| **Phase 1** | Project Initiation | **P102** | Stakeholder Register |
| **Phase 1** | Project Initiation | **P103** | Project Management Plan |
| **Phase 1** | Project Initiation | **P104** | Initial Risk Assessment |
| **Phase 1** | Project Initiation | **P105** | Project Kickoff Presentation |
| **Phase 2** | Requirements Analysis | **P201** | Software Requirement Specification SRS |
| **Phase 2** | Requirements Analysis | **P202** | Use Case Specification |
| **Phase 2** | Requirements Analysis | **P203** | User Story Documents |
| **Phase 2** | Requirements Analysis | **P204** | Requirement Traceability Matrix RTM |
| **Phase 2** | Requirements Analysis | **P205** | Business Process Flow Diagram |
| **Phase 3** | Architecture & Design | **P301** | System Architecture Document |
| **Phase 3** | Architecture & Design | **P302** | High Level Design HLD |
| **Phase 3** | Architecture & Design | **P303** | Low Level Design LLD |
| **Phase 3** | Architecture & Design | **P304** | Database Schema Design |
| **Phase 3** | Architecture & Design | **P305** | API Specification |
| **Phase 4** | Development & Coding | **P401** | Source Code Repository Structure |
| **Phase 4** | Development & Coding | **P402** | Coding Standards Guidelines |
| **Phase 4** | Development & Coding | **P403** | Unit Test Cases & Results |
| **Phase 4** | Development & Coding | **P404** | Code Review Documentation |
| **Phase 4** | Development & Coding | **P405** | Build & Deployment Scripts |
| **Phase 5** | Testing & QA | **P501** | Test Strategy Plan |
| **Phase 5** | Testing & QA | **P502** | Test Cases & Scripts |
| **Phase 5** | Testing & QA | **P503** | Defect Tracking Report |
| **Phase 5** | Testing & QA | **P504** | User Acceptance Testing UAT Sign-off |
| **Phase 5** | Testing & QA | **P505** | Performance & Security Test Report |
| **Phase 6** | Deployment & Release | **P601** | Deployment Plan & Checklist |
| **Phase 6** | Deployment & Release | **P602** | Release Notes |
| **Phase 6** | Deployment & Release | **P603** | Operational Handover Document |
| **Phase 6** | Deployment & Release | **P604** | Disaster Recovery & Rollback Plan |
| **Phase 6** | Deployment & Release | **P605** | System Admin Guide |
| **Phase 7** | Post-Implementation & Maintenance | **P701** | Post Implementation Review PIR |
| **Phase 7** | Post-Implementation & Maintenance | **P702** | User Training Manual |
| **Phase 7** | Post-Implementation & Maintenance | **P703** | System Support Maintenance Guide |
| **Phase 7** | Post-Implementation & Maintenance | **P704** | SLA & Maintenance Agreement |
| **Phase 7** | Post-Implementation & Maintenance | **P705** | Enhancement Request Log |

---

### 3. Key Technical & Governance Capabilities
1. **Multi-Format Ingestion**: Supports `.xlsx`, `.docx`, `.pptx`, `.xml`, `.pdf`, `.html`, `.txt`.
2. **Maker-Checker Workflow**: Makers upload documents or sync via downloadable form templates; Checkers review and Approve or Reject with comment trail.
3. **Automatic Folder Watcher**: Background service scans `./ingest_folder` every 5 seconds, auto-detects Document IDs (`P101`..`P705`), registers deliverables, and logs audit events.
4. **Direct Template Update Sync**: Users can download standard Excel form templates, edit field entries, click upload/save, and sync data directly into portal document forms.
5. **PDF & Excel Reporting**: Online report viewer + downloadable OpenPDF and Apache POI report generators with approval status, timestamps, and approver names.
6. **Local Ollama LLM RAG Service**: RAG microservice providing vector embeddings, semantic search over uploaded documents, SSE chat streaming with citations, and document recommendations.
