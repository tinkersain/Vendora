# 🛒 Vendora - Campus Microservices Ecosystem

Vendora is an enterprise-grade, distributed microservices platform designed for campus communities. It provides secure user management, a campus buy-and-sell marketplace, eco-friendly scrap pickup requests, campus helpdesk ticketing, and integrated simulated payment processing.

---

## 🏛 Architecture Overview

The system is built on Spring Boot 3.x / 4.x and Spring Cloud, following a resilient microservices architecture:

```
                                    +--------------------+
                                    |    Client / App    |
                                    +---------+----------+
                                              |
                                              v
                              +-------------------------------+
                              |   API Gateway (Port: 8080)    |
                              |   (JWT Validation & Routing)  |
                              +---------------+---------------+
                                              |
       +--------------------+-----------------+--------------------+--------------------+
       |                    |                 |                    |                    |
       v                    v                 v                    v                    v
+--------------+     +--------------+  +---------------+    +---------------+    +---------------+
| Auth Service |     | User Service |  |  Marketplace  |    | Scrap Service |    | Helpdesk Svc  |
| (Port: 8082) |---->| (Port: 8081) |  | (Port: 8083)  |    | (Port: 8085)  |    | (Port: 8084)  |
|  [Circuit    |     +--------------+  +---------------+    +---------------+    +---------------+
|   Breaker]   |                                                    |                    |
+--------------+                                                    v                    v
       |                                                    +---------------+    +---------------+
       |                                                    |    Payment    |    |   Database    |
       |                                                    | Service: 8086 |    |  vendora_db   |
       |                                                    +---------------+    +---------------+
       v
+-----------------------------+
| Eureka Discovery Server     |
| (Service Registry: 8761)    |
+-----------------------------+
```

---

## 🔌 Microservices & Port Map

| Microservice | Port | Database | Primary Responsibility |
| :--- | :---: | :---: | :--- |
| **`vendora-eureka-server`** | `8761` | None | Netflix Eureka Service Registry & Discovery server |
| **`vendora-api-gateway`** | `8080` | None | Edge reverse proxy, unified entry point & JWT authentication filter |
| **`vendora-user-service`** | `8081` | MySQL (`vendora_db`) | User profiles, registrations, roles & campus representatives |
| **`vendora-auth-service`** | `8082` | None | JWT token issuance, login authentication & Resilience4j circuit breaker |
| **`vendora-marketplace-service`** | `8083` | MySQL (`vendora_db`) | Item listings (buy/sell) & purchase negotiation requests |
| **`vendora-helpdesk-service`** | `8084` | MySQL (`vendora_db`) | Campus support ticket management, status transitions & comments |
| **`vendora-scrap-service`** | `8085` | MySQL (`vendora_db`) | Scrap collection requests, campus representative assignments |
| **`vendora-payment-service`** | `8086` | MySQL (`vendora_db`) | Simulated payment transactions, status tracking & verification |

---

## 🛠 Tech Stack & Prerequisites

- **Java Development Kit (JDK)**: Java 17 or higher
- **Relational Database**: MySQL 8.0 or higher running on port `3306`
- **Framework**: Spring Boot 3.x / 4.x & Spring Cloud
- **Security**: Spring Security 6, JJWT (HMAC-SHA256)
- **Fault Tolerance**: Resilience4j Circuit Breaker (in `vendora-auth-service` calling `vendora-user-service`)
- **Boilerplate Reduction**: Project Lombok (`@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`)
- **Code Coverage**: JaCoCo ($\ge 92\%$ branch coverage, $\ge 93\%$ line coverage across all services)
- **Build Tool**: Apache Maven (Maven Wrapper `mvnw` / `mvnw.cmd` included in each service)

---

## 🚀 Setup & Installation Guide for Other Devices

### Step 1: Database Setup (MySQL)
1. Ensure your MySQL server is running on `localhost:3306`.
2. Connect to MySQL and import the included schema and initial seed data:
   ```bash
   mysql -u root -p < vendora_db.sql
   ```
   *Note: If your MySQL password is not `Owlly14341#` (the default in configuration), you can either set the environment variable:*
   ```powershell
   $env:SPRING_DATASOURCE_PASSWORD="your_mysql_password"
   $env:SPRING_DATASOURCE_USERNAME="root"
   ```
   *or update the password in each service's `src/main/resources/application.properties`.*

---

### Step 2: Build & Verify (Optional)
To build any microservice and run its test suite using the embedded Maven wrapper:
```powershell
cd vendora-eureka-server/vendora-eureka-server
.\mvnw.cmd clean test
```
Or use the convenience helper script at the root:
```powershell
powershell -ExecutionPolicy Bypass -File tools.ps1 -Action coverage
```

---

### Step 3: Starting the Microservices

#### Option A: Automated Startup (Windows PowerShell)
Run the root startup script which launches all 8 services in the correct sequence with log redirection:
```powershell
powershell -ExecutionPolicy Bypass -File start-services.ps1
```
Logs for all background services will be available in `.service-logs/`.

To stop all services:
```powershell
powershell -ExecutionPolicy Bypass -File stop-services.ps1
```

#### Option B: Manual Startup Order (Any OS)
If starting manually, **always follow this strict sequence**:

1. **Eureka Registry**:
   ```bash
   cd vendora-eureka-server/vendora-eureka-server
   ./mvnw spring-boot:run
   ```
   *Wait until Eureka starts at `http://localhost:8761`.*

2. **Core User & Auth Services**:
   ```bash
   cd vendora-user-service/vendora-user-service && ./mvnw spring-boot:run
   cd vendora-auth-service/vendora-auth-service && ./mvnw spring-boot:run
   ```

3. **Domain Services**:
   ```bash
   cd vendora-marketplace-service/vendora-marketplace-service && ./mvnw spring-boot:run
   cd vendora-helpdesk-service/vendora-helpdesk-service && ./mvnw spring-boot:run
   cd vendora-scrap-service/vendora-scrap-service && ./mvnw spring-boot:run
   cd vendora-payment-service/vendora-payment-service && ./mvnw spring-boot:run
   ```

4. **API Gateway**:
   ```bash
   cd vendora-api-gateway/vendora-api-gateway && ./mvnw spring-boot:run
   ```

---

### Step 4: Starting the Frontend

Requires Node.js 22.12 or higher. With the backend running:
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`. If the gateway is not on `http://localhost:8080`, set `VITE_API_URL` before starting.

---

## 🧪 Automated End-to-End Test Suite

Vendora includes a complete automated end-to-end regression script that registers users, authenticates via JWT, creates marketplace listings, places buy requests, files scrap pickup requests, generates payments, and opens helpdesk tickets:

```powershell
powershell -ExecutionPolicy Bypass -File demo-e2e.ps1
```

---

## 🛡 Fault Tolerance & Circuit Breaker

`vendora-auth-service` communicates with `vendora-user-service` to verify user existence during credential authentication. This communication is guarded by a **Resilience4j Circuit Breaker**:
- **Sliding Window**: 10 calls (ring buffer)
- **Failure Rate Threshold**: 50%
- **Wait Duration in Open State**: 5,000 ms (5 seconds)
- **Automatic Fallback**: If the User Service is unreachable or slow, the circuit transitions to `OPEN` and executes a safe fallback mechanism returning an explicit service-unavailable error without cascading thread pool exhaustion.

---

## 📚 Interactive API Documentation (Swagger / OpenAPI)

Once services are running, interactive Swagger UI dashboards are accessible:
- **API Gateway Aggregated Routes**: `http://localhost:8080`
- **User Service**: `http://localhost:8081/swagger-ui.html`
- **Auth Service**: `http://localhost:8082/swagger-ui.html`
- **Marketplace Service**: `http://localhost:8083/swagger-ui.html`
- **Helpdesk Service**: `http://localhost:8084/swagger-ui.html`
- **Scrap Service**: `http://localhost:8085/swagger-ui.html`
- **Payment Service**: `http://localhost:8086/swagger-ui.html`
- **Eureka Dashboard**: `http://localhost:8761`
