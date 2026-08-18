#!/bin/bash
echo "===================================================================="
echo "Starting Software Development Document Environment (Linux)"
echo "===================================================================="

# Kill any running services on ports 8080, 5000, 3000
kill $(lsof -t -i :8080) 2>/dev/null || true
kill $(lsof -t -i :5000) 2>/dev/null || true
kill $(lsof -t -i :3000) 2>/dev/null || true

echo "[1/3] Starting Spring Boot Java Application (Port 8080)..."
mvn spring-boot:run > spring_boot.log 2>&1 &

echo "[2/3] Starting Flask RAG AI Service (Port 5000)..."
python3 rag_service/app.py > flask_rag.log 2>&1 &

echo "[3/3] Starting React Vite Frontend (Port 3000)..."
(cd frontend && npm run dev) > frontend.log 2>&1 &

echo "Application startup sequence completed."
echo "Web Portal: http://localhost:3000"
echo "Swagger UI: http://localhost:8080/swagger-ui.html"
