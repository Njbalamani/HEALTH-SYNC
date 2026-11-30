# HEALTHSYNC — Deployment Repository

HEALTHSYNC is an enterprise hospital and healthcare operations management platform. This repository hosts the production-ready source tree in [`Healyh-Sync/`](Healyh-Sync/README.md), including the Spring Boot backend, React TypeScript frontend, Docker infrastructure, API documentation, and operational runbooks.

> **Main implementation:** [`Healyh-Sync/`](Healyh-Sync/README.md)  
> **Owner:** N J Bala Manikantan

---

## Table of Contents

1. [At a Glance](#at-a-glance)
2. [What the Platform Covers](#what-the-platform-covers)
3. [Repository Layout](#repository-layout)
4. [System Architecture](#system-architecture)
5. [Deployment Flow](#deployment-flow)
6. [Authentication Flow](#authentication-flow)
7. [Clinical Operations Flow](#clinical-operations-flow)
8. [Data Model](#data-model)
9. [Requirements](#requirements)
10. [Quick Start with Docker](#quick-start-with-docker)
11. [Local Development](#local-development)
12. [Environment Configuration](#environment-configuration)
13. [API Surface](#api-surface)
14. [Security and Clinical Safety](#security-and-clinical-safety)
15. [Verification Evidence](#verification-evidence)
16. [Troubleshooting](#troubleshooting)
17. [Roadmap](#roadmap)
18. [License](#license)

---

## At a Glance

| Area | Technology | Default endpoint | Purpose |
| --- | --- | --- | --- |
| Frontend | React 19, TypeScript, Vite, nginx | <http://localhost:5173> | Role-aware hospital operations console |
| Backend | Spring Boot 3.5, Java 21+, Maven | <http://localhost:8080/api/v1> | REST API and business rules |
| API documentation | Springdoc OpenAPI | <http://localhost:8080/swagger-ui.html> | Interactive API reference |
| Health checks | Spring Boot Actuator | <http://localhost:8080/actuator/health> | Container and uptime monitoring |
| Database | PostgreSQL 16 | `localhost:5432` | System of record |
| Cache | Redis 7 | `localhost:6379` | Hot lookup and token state |
| Events | Kafka 3.7 KRaft | `localhost:9092` | Notification domain events |
| Admin tool | pgAdmin 4 | <http://localhost:5050> | Optional `tools` profile |

---

## What the Platform Covers

| Module | Capabilities |
| --- | --- |
| Identity and access | JWT login, refresh-token rotation, RBAC, user lifecycle, audit logging |
| Patient management | Registration, demographics, search, secure document upload/download |
| Scheduling | Appointment booking, conflict checks, doctor availability, check-in |
| Clinical | Doctor directory, staff shifts, EHR records, encounter documentation |
| Pharmacy | Inventory, batches, expiry tracking, low-stock controls, dispensing rules |
| Laboratory | Test catalog, orders, specimens, results, approval workflow |
| Billing | Invoices, payments, sandbox-only payment mode, revenue reporting |
| Insurance | Policies, coverage, claims, claim review |
| Inpatient | Wards, beds, admissions, discharge workflow |
| Analytics | Live dashboard metrics derived from database records |
| Notifications | Kafka events and WebSocket delivery |
| Governance | Immutable-style audit trail, patient-scoped access checks, field-level encryption |

### Application Pages

| # | Page | Route | Primary purpose |
| --- | --- | --- | --- |
| 1 | Landing | `/` | Product introduction and sign-in entry |
| 2 | Login | `/login` | Authentication |
| 3 | Dashboard | `/dashboard` | Operational overview |
| 4 | Patients | `/patients` | Patient registration and demographics |
| 5 | Appointments | `/appointments` | Scheduling lifecycle |
| 6 | Doctors | `/doctors` | Provider directory |
| 7 | Medical Records | `/medical-records` | Clinical documentation |
| 8 | Pharmacy | `/pharmacy` | Medication inventory |
| 9 | Laboratory | `/laboratory` | Orders, specimens, results |
| 10 | Billing | `/billing` | Invoices and payments |
| 11 | Insurance | `/insurance` | Policies and claims |
| 12 | Beds | `/beds` | Ward and bed management |
| 13 | Analytics | `/analytics` | Operational and financial reporting |
| 14 | Administration | `/administration` | Users, roles, and audit oversight |

---

## Repository Layout

```text
HEALTH-SYNC/
├── Healyh-Sync/
│   ├── backend/                 Spring Boot application and unit tests
│   ├── frontend/                React + TypeScript SPA
│   ├── docker/                  Dockerfiles and nginx configuration
│   ├── documentation/           Architecture, API, database, security, runbook
│   ├── storage/documents/       Local document storage mount
│   ├── docker-compose.yml       Full local stack
│   ├── .env.example             Environment template
│   ├── start.ps1                Windows bootstrap helper
│   └── README.md                Main implementation guide
└── README.md                    Repository overview
```

---

## System Architecture

```mermaid
flowchart LR
    U[User Browser] -->|HTTPS / REST| N[nginx Frontend :5173]
    N --> A[React TypeScript SPA]
    A -->|Bearer JWT /api/v1| B[Spring Boot API :8080]
    B --> C[Security + RBAC Filter Chain]
    C --> D[Domain Services]
    D --> P[(PostgreSQL 16)]
    D --> R[(Redis 7)]
    D --> K[[Kafka 3.7]]
    D --> F[(Document Storage)]
    D --> H[Actuator Health]
```

### Service Responsibilities

| Service | Responsibility |
| --- | --- |
| nginx | Serves the built SPA and proxies API traffic in the container stack |
| Backend | Enforces validation, authorization, workflow rules, audit events, and transactions |
| PostgreSQL | Stores operational and clinical metadata |
| Redis | Supports token and hot-cache paths |
| Kafka | Carries notification events away from request transactions |
| Document storage | Keeps uploaded patient files outside the database |

---

## Deployment Flow

```mermaid
flowchart TD
    DEV[Developer Push] --> GH[GitHub Repository]
    GH --> CLONE[Clone Repository]
    CLONE --> ENV[Create .env From Template]
    ENV --> UP[docker compose up -d --build]
    UP --> PG[PostgreSQL Healthy]
    UP --> RD[Redis Healthy]
    UP --> KF[Kafka Healthy]
    UP --> BE[Backend Built And Healthy]
    UP --> FE[Frontend Built And Served]
    BE --> API[/actuator/health = UP/]
    API --> USER[Hospital User Console Ready]
```

### Container Startup Order

```mermaid
flowchart LR
    PG[PostgreSQL] --> BE[Backend]
    RD[Redis] --> BE
    KF[Kafka] --> BE
    BE --> FE[Frontend]
```

---

## Authentication Flow

```mermaid
sequenceDiagram
    participant U as User
    participant F as React Frontend
    participant A as Auth API
    participant D as PostgreSQL
    participant K as Redis / Kafka

    U->>F: Enter email and password
    F->>A: POST /api/v1/auth/login
    A->>D: Load user, roles, and status
    D-->>A: Verified user record
    A->>K: Record login audit / notification event
    A-->>F: Access JWT + refresh token
    F->>A: Protected request with Authorization: Bearer
    A->>D: Resolve current user and roles
    A-->>F: Authorized response
```

### Token Rules

- Access tokens are signed with JJWT using a configured secret with at least 32 bytes.
- Refresh tokens are opaque, stored as SHA-256 hashes, and rotated on use.
- Passwords are BCrypt hashes.
- Sensitive fields use AES-GCM column conversion.
- Patient-scoped endpoints verify that a `PATIENT` account can only access its own record.

---

## Clinical Operations Flow

```mermaid
flowchart TD
    A[Appointment Booked] --> B[Patient Check-In]
    B --> C[Consultation and EHR Entry]
    C --> D{Additional Work Needed?}
    D -->|Laboratory| E[Create Lab Order]
    D -->|Pharmacy| F[Create Prescription]
    D -->|None| G[Complete Encounter]
    E --> H[Collect Specimen]
    H --> I[Enter and Approve Result]
    F --> J[Verify Stock and Dispense]
    I --> K[Generate Invoice]
    J --> K
    G --> K
    K --> L[Payment or Insurance Claim]
    L --> M[Analytics and Audit Trail]
```

### Operational Controls

- Appointment conflict checks prevent overlapping doctor bookings.
- Insufficient-role and patient-access violations return `403`.
- Sandbox-only payment mode is enabled by default.
- No fabricated diagnoses, results, payments, or admissions are seeded.

---

## Data Model

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : has
    USERS }o--o{ ROLES : assigned
    PATIENTS ||--o{ APPOINTMENTS : books
    DOCTORS ||--o{ APPOINTMENTS : attends
    PATIENTS ||--o{ MEDICAL_RECORDS : owns
    APPOINTMENTS ||--o| MEDICAL_RECORDS : produces
    PATIENTS ||--o{ LAB_REQUESTS : has
    LAB_REQUESTS ||--o| LAB_RESULTS : yields
    PATIENTS ||--o{ INVOICES : billed
    INVOICES ||--o{ PAYMENTS : settled_by
    PATIENTS ||--o{ INSURANCE_POLICIES : covered_by
    INSURANCE_POLICIES ||--o{ INSURANCE_CLAIMS : supports
    WARDS ||--o{ BEDS : contains
    BEDS ||--o{ ADMISSIONS : assigned
    PATIENTS ||--o{ ADMISSIONS : admitted
```

Detailed entity and index documentation is available in `documentation/database-schema.md`.

---

## Requirements

| Requirement | Minimum / verified version | Needed for |
| --- | --- | --- |
| Java JDK | 21+ (verified on JDK 26) | Backend build and runtime |
| Maven | 3.10+ | Backend dependency management and packaging |
| Node.js | 20+ (verified on 24.x) | Frontend tooling |
| npm | 10+ | Frontend dependency management |
| Docker Engine | 24+ (verified on 29.x) | Container stack |
| Docker Compose | v2 | Multi-service orchestration |
| PostgreSQL | 16 | Primary database |
| Redis | 7 | Cache and token state |
| Kafka | 3.7 KRaft | Notification events |
| PowerShell | 5.1+ | `start.ps1` helper on Windows |

> On Windows PowerShell, use `npm.cmd` if `npm.ps1` is blocked by execution policy.

---

## Quick Start with Docker

From the repository root:

```powershell
git clone https://github.com/Njbalamani/HEALTH-SYNC.git
cd HEALTH-SYNC\Healyh-Sync
Copy-Item .env.example .env
```

Replace every `replace-with-` value in `.env`, then start the stack:

```powershell
docker compose up -d --build
```

Verify and inspect:

```powershell
docker compose ps
docker compose logs -f backend
Invoke-RestMethod http://localhost:8080/actuator/health
```

Open:

- Frontend: <http://localhost:5173>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- API docs JSON: <http://localhost:8080/v3/api-docs>
- Health: <http://localhost:8080/actuator/health>

Optional admin tooling:

```powershell
docker compose --profile tools up -d pgadmin
```

Stop and clean:

```powershell
docker compose down
docker compose down -v
```

Windows helper:

```powershell
powershell -ExecutionPolicy Bypass -File .\start.ps1
```

---

## Local Development

### Backend

```powershell
$env:SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/healthsync'
$env:SPRING_DATASOURCE_USERNAME='healthsync'
$env:SPRING_DATASOURCE_PASSWORD='your-db-password'
$env:SPRING_DATA_REDIS_HOST='localhost'
$env:SPRING_KAFKA_BOOTSTRAP_SERVERS='localhost:9092'
$env:JWT_SECRET='base64-secret-at-least-32-bytes'
$env:JWT_REFRESH_SECRET='different-base64-secret-at-least-32-bytes'
$env:HEALTHSYNC_ENCRYPTION_KEY='base64-key-exactly-32-bytes'
$env:HEALTHSYNC_ADMIN_EMAIL='admin@healthsync.local'
$env:HEALTHSYNC_ADMIN_PASSWORD='your-admin-password'

mvn -f backend/pom.xml test
mvn -f backend/pom.xml package -DskipTests
mvn -f backend/pom.xml spring-boot:run
```

### Frontend

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
npm.cmd run typecheck
npm.cmd run lint
npm.cmd run build
```

macOS/Linux equivalent:

```bash
cd frontend
npm install
npm run dev
npm run typecheck
npm run lint
npm run build
```

### Secret Generation

PowerShell:

```powershell
function New-Secret([int] $bytes) {
    $buffer = New-Object byte[] $bytes
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($buffer)
    [Convert]::ToBase64String($buffer)
}
New-Secret 48   # JWT_SECRET
New-Secret 48   # JWT_REFRESH_SECRET
New-Secret 32   # HEALTHSYNC_ENCRYPTION_KEY
```

macOS/Linux:

```bash
openssl rand -base64 48   # JWT_SECRET
openssl rand -base64 48   # JWT_REFRESH_SECRET
openssl rand -base64 32   # HEALTHSYNC_ENCRYPTION_KEY
```

---

## Environment Configuration

| Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `POSTGRES_DB` | No | `healthsync` | Database name |
| `POSTGRES_USER` | No | `healthsync` | Database user |
| `POSTGRES_PASSWORD` | Yes | — | Database password |
| `SPRING_DATASOURCE_URL` | No | Docker service URL | JDBC connection string |
| `SPRING_DATASOURCE_USERNAME` | No | `healthsync` | JDBC user |
| `SPRING_DATASOURCE_PASSWORD` | Yes | — | JDBC password |
| `SPRING_DATA_REDIS_HOST` | No | `redis` | Redis host |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | No | `kafka:9092` | Kafka bootstrap servers |
| `JWT_SECRET` | Yes | — | Access-token signing secret |
| `JWT_REFRESH_SECRET` | Yes | — | Separate refresh secret used by deployment tooling |
| `HEALTHSYNC_ENCRYPTION_KEY` | Yes | — | Base64 AES key, exactly 32 bytes |
| `HEALTHSYNC_ADMIN_EMAIL` | Yes | — | Bootstrap administrator email |
| `HEALTHSYNC_ADMIN_PASSWORD` | Yes | — | Bootstrap administrator password |
| `HEALTHSYNC_DOCUMENT_STORAGE` | No | `/app/storage/documents` | Uploaded document directory |
| `VITE_API_URL` | No | `http://localhost:8080/api/v1` | Frontend API base URL |
| `PGADMIN_DEFAULT_EMAIL` | Tools profile | — | pgAdmin login email |
| `PGADMIN_DEFAULT_PASSWORD` | Tools profile | — | pgAdmin login password |

---

## API Surface

All responses use the envelope:

```json
{
  "success": true,
  "message": "Operation completed",
  "data": {},
  "errors": null
}
```

| Group | Base route | Representative endpoints |
| --- | --- | --- |
| Authentication | `/api/v1/auth` | `login`, `refresh`, `logout`, `me` |
| Patients | `/api/v1/patients` | List, create, update, documents |
| Appointments | `/api/v1/appointments` | Schedule, reschedule, cancel, check-in |
| Doctors | `/api/v1/doctors` | Directory, availability |
| Medical records | `/api/v1/medical-records` | Create and list encounters |
| Pharmacy | `/api/v1/pharmacy` | Inventory and dispensing |
| Laboratory | `/api/v1/laboratory` | Tests, requests, results |
| Billing | `/api/v1/billing` | Invoices and payments |
| Insurance | `/api/v1/insurance` | Policies and claims |
| Beds | `/api/v1/beds` | Wards, beds, admissions |
| Analytics | `/api/v1/analytics` | Dashboard summary |
| Administration | `/api/v1/admin` | Users, roles, audit logs |

Full endpoint documentation is generated at Swagger UI and stored in `documentation/api-reference.md`.

---

## Security and Clinical Safety

- Role-based access control for eight operational roles.
- Patient-level access restriction for patient accounts.
- JWT authentication with refresh-token rotation and hashed storage.
- AES-GCM encryption for sensitive column data.
- BCrypt password hashing.
- Validated file uploads with path-traversal protection.
- Audit logging for security-relevant actions.
- Kafka events keep asynchronous work outside request transactions.
- Payment mode is sandbox-only by default.
- Seed data contains users, catalogs, wards, beds, and one demographic-only demo patient; no fabricated clinical outcomes.

---

## Verification Evidence

| Check | Result |
| --- | --- |
| Backend compile and unit tests | Passed — 5 tests, 0 failures |
| Backend package | Passed — executable Spring Boot JAR produced |
| Frontend typecheck | Passed |
| Frontend lint | Passed |
| Frontend production build | Passed |
| Docker Compose validation | Passed for default and `tools` profiles |
| Runtime smoke test | Passed — health UP, login OK, `/auth/me`, `/patients`, and analytics authorized |

The executable artifact is produced at `backend/target/healthsync-backend-1.0.0.jar`.

---

## Troubleshooting

| Symptom | Resolution |
| --- | --- |
| `npm.ps1 cannot be loaded` | Use `npm.cmd` on Windows PowerShell |
| `mvn` not found | Install Maven 3.10+ or use a Maven wrapper in your environment |
| Port 5432 already in use | Stop conflicting PostgreSQL processes or remap the host port |
| Password authentication failed | Remove the old Compose volume or align `.env` with the initialized database |
| Backend 401 on protected routes | Confirm the `Authorization: Bearer <token>` header and JWT secret consistency |
| Kafka warning during smoke test | Kafka is not required for authentication; start it with the full Compose stack |
| Frontend shows fallback data | Backend API is unavailable; check `VITE_API_URL` and backend health |

---

## Roadmap

1. Add Flyway or Liquibase migrations for repeatable schema versioning.
2. Add integration tests with Testcontainers.
3. Add CI/CD workflow for build, test, image publish, and deployment.
4. Add production TLS and managed secret integration.
5. Add outpatient EHR templates and clinical coding support.
6. Add reporting exports and scheduled analytics snapshots.

---

## License

MIT License

Copyright (c) 2026 N J Bala Manikantan

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
