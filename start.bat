@echo off
echo ====================================================================
echo Starting Software Development Document Environment
echo ====================================================================

:: Kill existing processes if running
taskkill /FI "WINDOWTITLE eq SpringBoot_Backend*" /F 2>nul
taskkill /FI "WINDOWTITLE eq Flask_RAG*" /F 2>nul

echo [1/3] Starting Spring Boot Java Application (Port 8080)...
start "SpringBoot_Backend" cmd /k "mvn spring-boot:run"

echo [2/3] Starting Flask RAG AI Service (Port 5000)...
start "Flask_RAG" cmd /k "python rag_service/app.py"

echo [3/3] Starting React Vite Frontend (Port 3000)...
start "React_Frontend" cmd /k "cd frontend && npm run dev"

echo Application startup sequence completed.
echo Web Portal: http://localhost:3000
echo Swagger UI: http://localhost:8080/swagger-ui.html
pause
