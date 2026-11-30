# Database schema

PostgreSQL 16 is the system of record. The database and owner are `healthsync`. This document describes the core model used by the API; the backend migration tool is the authority for exact column types and constraint names.

## Conventions

- Primary keys are text identifiers such as `pat_123` unless a migration specifies UUIDs.
- Every table has `created_at` and `updated_at` timestamps.
- Every table containing patient data has a `patient_id` foreign key where applicable.
- Columns holding national identifiers, contact secrets, and free-text clinical notes are encrypted before persistence with `HEALTHSYNC_ENCRYPTION_KEY`.
- Soft deletes use `deleted_at`; queries must exclude soft-deleted rows by default.
- Monetary values use `NUMERIC(14,2)` with an explicit currency code.

## Entity map

| Entity | Table | Purpose | Primary relationships | Key indexes |
| --- | --- | --- | --- | --- |
| User | `users` | Login identity and profile | Many roles through `user_roles`; many refresh tokens | Unique `email`, index `status`, index `created_at` |
| Role | `roles` | Named permission sets | Many users through `user_roles` | Unique `name` |
| User role | `user_roles` | RBAC assignment | `user_id`, `role_id` | Unique `(user_id, role_id)`, index `role_id` |
| Refresh token | `refresh_tokens` | Rotating refresh sessions | `user_id` | Unique `token_hash`, index `(user_id, expires_at)` |
| Department | `departments` | Organizational unit | Many doctors, beds, and users | Unique `code`, index `parent_department_id` |
| Doctor | `doctors` | Provider profile and specialty | `user_id`, `department_id`, many appointments | Unique `user_id`, index `department_id`, index `specialty` |
| Patient | `patients` | Demographics and medical record number | Many appointments, records, invoices, policies | Unique `medical_record_number`, index `status`, index `(last_name, first_name)`, index `assigned_doctor_id` |
| Appointment | `appointments` | Scheduling and lifecycle | `patient_id`, `doctor_id`, `department_id` | Index `(doctor_id, starts_at)`, index `(patient_id, starts_at)`, index `status`, unique exclusion on overlapping confirmed slots when supported |
| Medical record | `medical_records` | Clinical notes and encounters | `patient_id`, `doctor_id`, `appointment_id`, `document_id` | Index `(patient_id, recorded_at DESC)`, index `doctor_id`, index `encounter_type` |
| Document | `documents` | Metadata for files in `/app/storage/documents` | `patient_id`, `uploaded_by_user_id`, referenced by records | Index `(patient_id, created_at DESC)`, index `storage_key`, index `content_type` |
| Laboratory order | `laboratory_orders` | Test requests | `patient_id`, `ordered_by_user_id`, `appointment_id` | Index `(patient_id, ordered_at DESC)`, index `status`, index `test_code` |
| Laboratory result | `laboratory_results` | Result values and interpretation metadata | `order_id`, `performed_by_user_id` | Unique `order_id` per result version, index `(order_id, version)`, index `abnormal_flag` |
| Medication | `medications` | Formulary catalog | Many inventory rows and prescriptions | Unique `code`, index `generic_name`, index `controlled_flag` |
| Pharmacy inventory | `pharmacy_inventory` | Stock by location and batch | `medication_id`, `department_id` | Unique `(medication_id, batch_number, department_id)`, index `expires_at`, index `quantity_on_hand` |
| Prescription | `prescriptions` | Clinician-authorized medication order | `patient_id`, `prescriber_id`, `medication_id` | Index `(patient_id, prescribed_at DESC)`, index `prescriber_id`, index `status` |
| Medication dispense | `medication_dispenses` | Fulfillment of a prescription | `prescription_id`, `inventory_id`, `dispensed_by_user_id` | Index `(prescription_id, dispensed_at)`, index `inventory_id` |
| Insurance policy | `insurance_policies` | Coverage details | `patient_id` | Index `(patient_id, effective_from DESC)`, index `payer_name`, index `policy_number` |
| Insurance claim | `insurance_claims` | Claim submissions and adjudication | `patient_id`, `invoice_id`, `policy_id` | Index `(patient_id, submitted_at DESC)`, index `invoice_id`, index `status` |
| Billing invoice | `billing_invoices` | Charges and balances | `patient_id`, `appointment_id` | Unique `invoice_number`, index `(patient_id, issued_at DESC)`, index `status`, index `due_at` |
| Invoice item | `invoice_items` | Line-level charges | `invoice_id` | Index `invoice_id`, index `service_code` |
| Payment | `payments` | Sandbox or external payment records | `invoice_id`, `recorded_by_user_id` | Index `(invoice_id, paid_at)`, index `external_reference`, index `status` |
| Bed | `beds` | Physical bed inventory | `department_id`, `room_id` | Unique `bed_code`, index `(department_id, status)` |
| Bed assignment | `bed_assignments` | Occupancy history | `bed_id`, `patient_id`, `assigned_by_user_id` | Index `(bed_id, starts_at)`, index `(patient_id, starts_at DESC)`, partial unique active assignment per bed |
| Audit log | `audit_logs` | Security and clinical access trail | `user_id`, `patient_id` when applicable | Index `(occurred_at DESC)`, index `user_id`, index `(patient_id, occurred_at DESC)`, index `event_type` |
| Outbox event | `outbox_events` | Reliable Kafka publication | None; immutable rows | Index `(published_at, created_at)`, index `aggregate_type`, index `aggregate_id` |

## Relationships

```text
users 1--N user_roles N--1 roles
users 1--N refresh_tokens
users 1--0..1 doctors
departments 1--N doctors
departments 1--N beds
departments 1--N departments

patients 1--N appointments
doctors 1--N appointments
appointments 1--N medical_records
appointments 0..1--N billing_invoices
appointments 0..1--N laboratory_orders

patients 1--N medical_records
patients 1--N documents
patients 1--N laboratory_orders
laboratory_orders 1--N laboratory_results

patients 1--N prescriptions
prescribers/users 1--N prescriptions
prescriptions 1--N medication_dispenses
medications 1--N pharmacy_inventory
pharmacy_inventory 1--N medication_dispenses

patients 1--N insurance_policies
patients 1--N insurance_claims
insurance_policies 1--N insurance_claims
billing_invoices 1--N insurance_claims
billing_invoices 1--N invoice_items
billing_invoices 1--N payments

patients 1--N bed_assignments
beds 1--N bed_assignments

users 0..1--N audit_logs
patients 0..1--N audit_logs
```

## Integrity rules

- A patient cannot be hard-deleted while appointments, records, invoices, claims, or bed assignments reference it.
- Confirmed appointments must not overlap for the same doctor unless an explicit override is recorded.
- A dispense quantity must not exceed available stock and must reference an active prescription.
- An invoice balance cannot be negative; refunds are separate payment rows with a negative amount and an audit event.
- One bed can have only one active assignment at a time.
- One patient can have only one active bed assignment at a time when the policy is enabled.
- Audit rows and outbox rows are append-only; application code must not update or delete them.
- Refresh tokens are stored only as hashes; raw tokens are never persisted.

## Index strategy

- Patient-scoped queries always lead with `patient_id` so row-level scope checks remain selective.
- Time-series tables use descending timestamp indexes for recent-first pages.
- Status columns are indexed only where filters are common; low-cardinality columns rely on composite indexes.
- Audit queries combine actor or patient with time to avoid full scans.
- Full-text search over clinical notes is deferred until a compliant search index with field-level access control is implemented.
- Query plans should be reviewed after each migration; do not add indexes without measured need.

## Retention and backups

`audit_logs` and clinical tables have longer retention than cache-like data. `refresh_tokens` and expired `outbox_events` can be pruned on a schedule after publication and retention review. Backups must include the database and the document volume; restoring only one leaves references inconsistent.
