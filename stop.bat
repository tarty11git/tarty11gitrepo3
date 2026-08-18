@echo off
echo Stopping Software Development Document Environment...
taskkill /FI "WINDOWTITLE eq SpringBoot_Backend*" /F 2>nul
taskkill /FI "WINDOWTITLE eq Flask_RAG*" /F 2>nul
taskkill /FI "WINDOWTITLE eq React_Frontend*" /F 2>nul
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8080') do taskkill /PID %%a /F 2>nul
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :5000') do taskkill /PID %%a /F 2>nul
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :3000') do taskkill /PID %%a /F 2>nul
echo All processes stopped.
