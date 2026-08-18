# Product Paper: Software Development Document Environment
## Modern Enterprise SDLC Governance, Maker-Checker Workflows, and Local AI Retrieval-Augmented Generation (RAG)

---

### Executive Summary
The **Software Development Document Environment** (`com.cth.sdm`) represents a enterprise governance solution designed to streamline, validate, and audit software development lifecycle deliverables. By organizing deliverables across 7 distinct SDLC phases (`P101` through `P705`), integrating Maker-Checker approval pipelines, and coupling local Ollama LLM RAG intelligence (`llama3.2:latest` & `nomic-embed-text`), the platform guarantees total audit compliance and decision support for IT organization leadership.

---

### Key Architectural Highlights
- **Java 21 & Spring Boot 3.2**: Core service layer featuring Spring Data JPA, Spring Security with LDAP integration, and springdoc OpenAPI Swagger UI.
- **Multi-Database Agility**: Native support and build scripts for Oracle 19c/21c, PostgreSQL, and MS SQL Server.
- **Folder Watcher Ingestion**: Automated background ingestion handler monitoring folder directories.
- **Direct Template Update Sync**: Seamless Excel template upload updating portal forms directly.
- **Local Ollama LLM RAG**: Flask WSGI microservice with FAISS vector index and SSE chat streaming with citations.
