# Architecture

## System context

```text
Browser
  |
  | HTTPS/local HTTP
  v
nginx:5173 -> static React SPA
  |
  | REST /api/v1
  v
Spring Boot:8080
  |      |        |
  v      v        v
PostgreSQL  Redis  Kafka
  5432     6379    9092
```

## Runtime modules

| Module | Container image | Responsibility |
| --- | --- | --- |
| `frontend` | Built from `./frontend`, served by `nginx:1.27-alpine` | Delivers the SPA, forwards browser routes with an `index.html` fallback, and proxies no traffic by default |
| `backend` | Built from `./backend`, runtime `eclipse-temurin:21-jre` | Exposes REST APIs, enforces security, publishes and consumes events, and owns document storage |
| `postgres` | `postgres:16-alpine` | System of record for clinical, operational, and audit data |
| `redis` | `redis:7-alpine` | Token denylist, short-lived cache entries, and rate-limit counters |
| `kafka` | `apache/kafka:3.7.0` | KRaft single-broker event bus for domain events and integration outbox workers |
| `pgadmin` | `dpage/pgadmin4:8` | Optional database administration UI behind the `tools` profile |

## Backend layers

| Layer | Package responsibility | Typical contents |
| --- | --- | --- |
| Controller | HTTP boundary | Request validation, path variables, envelope responses, status codes |
| Security | Authentication and authorization | JWT filters, RBAC decisions, patient-scoped access checks, audit context |
| Service | Use cases and invariants | Scheduling rules, record workflows, billing calculations, event publication |
| Domain | Business model | Entities, value objects, domain events, policy interfaces |
| Repository | Persistence boundary | Spring Data JPA repositories, custom queries, transaction boundaries |
| Integration | External systems | Kafka producers/consumers, document storage, payment sandbox adapter |
| Configuration | Wiring and operational settings | Datasource, Redis, Kafka, encryption keys, OpenAPI, actuator, bootstrap admin |

Cross-cutting concerns are applied through filters and aspects: request correlation IDs, structured logging, validation, exception-to-envelope translation, field-level encryption, and audit writes.

## Frontend structure

| Area | Location | Responsibility |
| --- | --- | --- |
| Entry point | `src/main.tsx`, `src/App.tsx` | Router and application bootstrap |
| Pages | `src/pages` | The 14 application pages listed below |
| Components | `src/components` | Reusable shell, tables, headers, badges, CRUD scaffolding, route guards |
| Services | `src/services` | Axios client, token refresh, resource access, local demo data |
| Hooks | `src/hooks` | Data loading and summary composition |
| Context | `src/context` | Authentication state |
| Configuration | `src/config` | Navigation model and RBAC route map |
| Types | `src/types` | Shared API envelope and domain types |

## 14 pages

| Page | Route | Access model |
| --- | --- | --- |
| Landing | `/` | Public |
| Login | `/login` | Public |
| Hospital Dashboard | `/dashboard` | All authenticated roles |
| Patient Management | `/patients` | Clinical, front office, pharmacist, billing, patient |
| Appointment Management | `/appointments` | Most roles except pharmacist |
| Doctor Management | `/doctors` | Administrators and receptionists |
| Medical Records | `/medical-records` | Clinical roles and patient |
| Pharmacy | `/pharmacy` | Administrators, pharmacist, nurse |
| Laboratory | `/laboratory` | Clinical roles and patient |
| Billing | `/billing` | Front office and patient |
| Insurance | `/insurance` | Front office and patient |
| Bed Management | `/beds` | Clinical roles and receptionist |
| Analytics | `/analytics` | Administrators, doctor, billing officer |
| Administration | `/administration` | Super admin and hospital admin |

Client-side route access is a usability control only. Every corresponding API request must be authorized again on the server.

## Request flow

1. The browser sends a request with `Authorization: Bearer <access token>`.
2. The backend validates the JWT signature, expiry, and issuer, then loads the principal.
3. Security filters evaluate role requirements and patient scope before the controller executes.
4. The service layer enforces clinical and operational invariants inside a transaction.
5. Repositories read or write PostgreSQL; protected fields are encrypted before persistence.
6. Committed domain events are written to an outbox and published to Kafka.
7. Responses are wrapped as `{success, message, data, errors}`; failures are recorded in the audit log.

## Persistence and events

PostgreSQL is the authoritative source. Redis is disposable and rebuildable. Kafka topic offsets are retained in `kafka_data`, but all business state must be recoverable from PostgreSQL and the outbox. Document bytes live in the `documents_data` volume at `/app/storage/documents`, with metadata and authorization rules stored in PostgreSQL.

## Layer boundaries

- Controllers must not contain business rules or direct repository access.
- Services must not depend on HTTP types.
- Repositories must not perform authorization decisions.
- Patient visibility must be enforced in service queries, not only in UI filters.
- Events must describe committed facts and never be the sole source of clinical truth.
