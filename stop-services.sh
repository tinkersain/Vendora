#!/usr/bin/env bash
# ==============================================================================
# Vendora Microservices Stop Script (Linux / macOS)
# ==============================================================================

ports=(8761 8080 8081 8082 8083 8084 8085 8086)

echo "================================================================================"
echo "                 STOPPING VENDORA MICROSERVICES                                 "
echo "================================================================================"

for port in "${ports[@]}"; do
    pid=$(lsof -ti :$port 2>/dev/null || true)
    if [ -n "$pid" ]; then
        echo "[KILL] Terminating process PID $pid listening on port $port..."
        kill -9 $pid 2>/dev/null || true
    else
        echo "[OK] Port $port is already free."
    fi
done

echo "All target microservice ports cleared!"
