# API reference

All application endpoints are prefixed with `/api/v1`. Swagger UI is available at `/swagger-ui.html`, and the actuator health endpoint is `/actuator/health` outside the application prefix.

## Response envelope

Every application response uses the same shape:

```json
{
  "success": true,
  "message": "Request completed",
  "data": {},
  "errors": {}
}
```

| Field | Type | Meaning |
| --- | --- | --- |
| `success` | boolean | `true` when the use case completed |
| `message` | string | Human-readable result or failure summary |
| `data` | object, array, or null | Payload on success; `null` on most failures |
| `errors` | object | Field name to validation message map; `{}` when empty |

Failure example:

```json
{
  "success": false,
  "message": "Validation failed",
  "data": null,
  "errors": {
    "email": "A valid email is required",
    "password": "Password must be at least 12 characters"
  }
}
```

## Authentication

Send the access token on protected requests:

```text
Authorization: Bearer <access-token>
```

### POST `/api/v1/auth/login`

Request:

```json
{
  "email": "clinician@example.invalid",
  "password": "<development-password>"
}
```

Success `data`:

```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": "usr_123",
    "name": "Example Clinician",
    "email": "clinician@example.invalid",
    "roles": ["DOCTOR"]
  }
}
```

`example.invalid` addresses are documentation placeholders and are not accounts.

### POST `/api/v1/auth/refresh`

Request:

```json
{
  "refreshToken": "<refresh-token>"
}
```

Returns a new access token and, when rotation is enabled, a new refresh token. Reuse of a rotated token invalidates the family and produces `401`.

### POST `/api/v1/auth/logout`

Revokes the refresh token and denies the presented access token until expiry. Requires a bearer token.

### GET `/api/v1/auth/me`

Returns the authenticated user's profile and roles.

## Representative endpoints

| Method | Path | Roles | Purpose |
| --- | --- | --- | --- |
| GET | `/api/v1/patients` | Clinical, front office, pharmacist, billing, patient | Search patients within the caller's scope |
| POST | `/api/v1/patients` | Clinical, receptionist | Register a patient |
| GET | `/api/v1/patients/{patientId}` | Authorized scope | Read one patient |
| PATCH | `/api/v1/patients/{patientId}` | Clinical, receptionist | Update demographics |
| GET | `/api/v1/appointments` | Most authenticated roles | List appointments |
| POST | `/api/v1/appointments` | Clinical, receptionist, patient | Schedule an appointment |
| PATCH | `/api/v1/appointments/{id}` | Clinical, receptionist, patient | Reschedule or change status |
| GET | `/api/v1/doctors` | Administrators, receptionist, clinical | List providers |
| POST | `/api/v1/medical-records` | Clinical | Create a clinical note |
| GET | `/api/v1/medical-records/patients/{patientId}` | Treating clinical team, patient | Read a patient's record |
| POST | `/api/v1/laboratory/orders` | Clinical | Place an order |
| GET | `/api/v1/laboratory/orders` | Clinical, patient | List orders in scope |
| GET | `/api/v1/pharmacy/inventory` | Administrators, pharmacist, nurse | List stock |
| POST | `/api/v1/pharmacy/dispenses` | Pharmacist, nurse | Record a dispense after clinical authorization |
| GET | `/api/v1/billing/invoices` | Front office, patient | List invoices |
| POST | `/api/v1/billing/invoices/{id}/payments` | Billing officer, patient | Record a sandbox payment |
| GET | `/api/v1/insurance/policies` | Front office, patient | List policies |
| POST | `/api/v1/insurance/claims` | Billing officer | Submit a claim |
| GET | `/api/v1/beds` | Clinical, receptionist | Bed availability |
| POST | `/api/v1/beds/assignments` | Clinical, receptionist | Assign a bed |
| GET | `/api/v1/analytics/summary` | Administrators, doctor, billing officer | Dashboard aggregates |
| GET | `/api/v1/admin/users` | Administrators | User governance |
| GET | `/api/v1/audit-logs` | Super admin | Audit review |

## Example: create an appointment

Request:

```json
{
  "patientId": "pat_123",
  "doctorId": "doc_456",
  "startsAt": "2026-12-01T09:30:00Z",
  "durationMinutes": 30,
  "reason": "Follow-up"
}
```

Success `data`:

```json
{
  "id": "apt_789",
  "patientId": "pat_123",
  "doctorId": "doc_456",
  "startsAt": "2026-12-01T09:30:00Z",
  "endsAt": "2026-12-01T10:00:00Z",
  "status": "CONFIRMED"
}
```

## Example: list patients

Success `data`:

```json
{
  "items": [
    {
      "id": "pat_123",
      "medicalRecordNumber": "MRN-000123",
      "displayName": "Example Patient",
      "status": "ACTIVE"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1
}
```

Sensitive fields such as national identifiers, contact details, and clinical notes are omitted from list projections and returned only on authorized detail endpoints.

## Status codes

| Status | Meaning |
| --- | --- |
| 200 | Successful read or update |
| 201 | Resource created |
| 204 | Successful delete with no body |
| 400 | Validation or business rule failure |
| 401 | Missing, expired, or revoked credentials |
| 403 | Authenticated but not authorized |
| 404 | Not found, or intentionally hidden by patient scope |
| 409 | Conflict such as double-booking |
| 413 | Upload exceeds configured limit |
| 429 | Rate limit exceeded |
| 500 | Unexpected server error; details are logged, not returned |

## Operational endpoints

| Endpoint | Purpose |
| --- | --- |
| `GET /actuator/health` | Liveness and dependency health summary |
| `GET /actuator/info` | Build information when enabled |
| `GET /swagger-ui.html` | Interactive API documentation |
| `GET /v3/api-docs` | OpenAPI JSON |

Actuator and OpenAPI exposure should be restricted in shared environments.
