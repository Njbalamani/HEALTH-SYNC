# Roadmap

## Near term

- Add automated migration checks and schema contract tests.
- Add integration tests for auth rotation, patient scoping, and audit emission.
- Add CI validation of `docker compose config`, Dockerfile builds, frontend lint/typecheck, and backend tests.
- Document exact topic names, schemas, and retry policies for Kafka events.
- Add seed data that is explicitly synthetic and development-only.

## Platform hardening

- Move secrets to a managed secret store and remove file-based secrets from shared deployments.
- Terminate TLS at a managed ingress and restrict direct infrastructure port access.
- Add versioned encryption key rotation with a controlled re-encryption job.
- Add database encryption at rest, restricted backup access, and periodic restore drills.
- Add rate limiting, WAF rules, and anomaly detection for bulk record access.
- Replace single-broker KRaft with a production Kafka cluster and defined retention policies.

## Clinical interoperability

- Add HL7 v2 and FHIR adapters with mapping validation and provenance.
- Support standards-based terminology bindings with clinician review.
- Add controlled decision-support hooks with explicit advisory labeling and no autonomous actions.
- Add e-prescribing integration behind authorization and clinical governance.
- Add result-release workflows with verification and amendment history.

## Operations and observability

- Centralize structured logs, metrics, and traces with correlation ids.
- Add dashboards for service health, queue lag, failed logins, and audit anomalies.
- Add alerting with escalation paths and documented severity levels.
- Add disaster recovery objectives, tested failover, and immutable backup retention.

## User experience

- Add patient portal notifications with consent controls.
- Add accessible design audits and keyboard navigation coverage.
- Add reporting exports with role-aware filtering and watermarked audit records.
- Add mobile-responsive workflows for reception and ward use.

## Payments and administration

- Replace sandbox payment records with a separately governed payment provider integration.
- Add automated reconciliation, refund approvals, and financial controls.
- Add granular role customization, delegation, and periodic access review.
- Add tenant and hospital-level configuration for multi-facility deployments.
