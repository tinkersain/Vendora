#!/usr/bin/env bash
# ==============================================================================
# Vendora Microservices Startup Script (Linux / macOS)
# ==============================================================================

set -e

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$ROOT_DIR/.service-logs"
mkdir -p "$LOG_DIR"

echo "================================================================================"
echo "                 STARTING VENDORA MICROSERVICES                                 "
echo "================================================================================"

start_service() {
    local name=$1
    local port=$2
    local dir=$3

    echo "[STARTING] Launching $name on port $port..."
    (cd "$ROOT_DIR/$dir" && ./mvnw spring-boot:run) > "$LOG_DIR/${name}.log" 2> "$LOG_DIR/${name}.err.log" &
}

# 1. Start Eureka Registry first
start_service "vendora-eureka-server" 8761 "vendora-eureka-server/vendora-eureka-server"
echo "Waiting for Eureka Server to register..."
sleep 12

# 2. Start User & Auth services
start_service "vendora-user-service" 8081 "vendora-user-service/vendora-user-service"
start_service "vendora-auth-service" 8082 "vendora-auth-service/vendora-auth-service"
echo "Waiting for User & Auth services to initialize..."
sleep 10

# 3. Start Domain Services
start_service "vendora-marketplace-service" 8083 "vendora-marketplace-service/vendora-marketplace-service"
start_service "vendora-helpdesk-service" 8084 "vendora-helpdesk-service/vendora-helpdesk-service"
start_service "vendora-scrap-service" 8085 "vendora-scrap-service/vendora-scrap-service"
start_service "vendora-payment-service" 8086 "vendora-payment-service/vendora-payment-service"
echo "Waiting for domain services to initialize..."
sleep 10

# 4. Start Gateway
start_service "vendora-api-gateway" 8080 "vendora-api-gateway/vendora-api-gateway"

echo "================================================================================"
echo " All microservices launched! Logs are available in .service-logs/"
echo " Eureka Dashboard: http://localhost:8761"
echo " API Gateway:      http://localhost:8080"
echo "================================================================================"
