# Installation Instructions & Deployment Guide
## Application: Software Development Document Environment (`com.cth.sdm`)

---

### 1. Prerequisites
- **Java Development Kit (JDK)**: Java 21 LTS installed and configured (`JAVA_HOME`).
- **Apache Maven**: Version 3.8+ (`mvn`).
- **Node.js & npm**: Node.js 18+ and npm 9+ (`node -v`, `npm -v`).
- **Python**: Python 3.10+ (`python3 -m venv`).
- **Database**: Oracle 19c/21c/XE, PostgreSQL 14+, or MS SQL Server 2019+ (Optional H2 in-memory default fallback).
- **Ollama AI (Optional for RAG)**: Installed with pulled models:
  ```bash
  ollama pull llama3.2:latest
  ollama pull nomic-embed-text
  ```

---

### 2. Database Build & Setup
Execute the appropriate DDL build script from `src/main/resources/db/scripts/` based on target database engine:
- **Oracle**: `oracle.sql`
- **PostgreSQL**: `postgresql.sql`
- **SQL Server**: `sqlserver.sql`

---

### 3. Application Execution Scripts

#### Windows Environment
- **To Build**: Run `build.bat`
- **To Start Application**: Run `start.bat`
- **To Stop Application**: Run `stop.bat`
- **To Execute Unit Tests**: Run `run_tests.bat`

#### Linux Environment
- **To Build**: Run `mvn clean package && cd frontend && npm install && npm run build`
- **To Start Application**: Run `./start.sh`
- **To Stop Application**: Run `./stop.sh`
- **To Execute Unit Tests**: Run `./run_tests.sh`

---

### 4. Access URLs
- **Web Application Portal**: [http://localhost:3000](http://localhost:3000)
- **Spring Boot OpenAPI Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Flask RAG Microservice Health**: [http://localhost:5000/api/rag/health](http://localhost:5000/api/rag/health)
