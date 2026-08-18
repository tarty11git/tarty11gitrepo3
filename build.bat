@echo off
echo ====================================================================
echo Building Software Development Document Environment Package
echo ====================================================================

echo [1/3] Compiling and packaging Spring Boot Java Application...
call mvn clean package -DskipTests

echo [2/3] Installing and building React Vite Frontend...
cd frontend
call npm install
call npm run build
cd ..

echo [3/3] Build completed successfully.
pause
