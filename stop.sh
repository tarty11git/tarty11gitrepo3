#!/bin/bash
echo "Stopping Software Development Document Environment (Linux)..."
kill $(lsof -t -i :8080) 2>/dev/null || true
kill $(lsof -t -i :5000) 2>/dev/null || true
kill $(lsof -t -i :3000) 2>/dev/null || true
echo "All processes stopped."
