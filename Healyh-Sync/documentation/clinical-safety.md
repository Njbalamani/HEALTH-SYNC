# Clinical safety

HealthSync is an administrative and clinical workflow platform. It must not replace professional judgment.

## No fabricated diagnoses

- The system must not invent, infer as fact, or auto-complete diagnoses, findings, lab values, medication orders, or treatment plans that were not supplied or confirmed by an authorized clinician.
- Decision-support output is advisory, must be labeled as such, and must show its source and limitations.
- Generated text is a draft for clinician review and must never be committed to the record without explicit clinician confirmation.
- Missing data is displayed as unknown or not recorded; it is never filled with plausible but unverified values.
- Laboratory and imaging results are displayed only from authoritative source records with provenance and release status.

## Clinician responsibility

- Only appropriately licensed and authorized users may create, sign, amend, or release clinical content.
- The prescribing or ordering clinician remains responsible for verification, contraindication checks, dosage, and patient communication.
- Nurses and pharmacists follow documented protocols and escalate ambiguity to the responsible clinician.
- Record amendments preserve the original entry and create an audit trail rather than silently overwriting history.
- Break-glass access requires a reason and post-access review.

## Patient communication

- Patient-facing pages present data as recorded and avoid explanatory claims not present in the record.
- Alert thresholds, if shown, are educational and must direct patients to their care team.
- Emergency instructions must not be generated dynamically by the platform.

## Sandbox payments

- All payments in this repository are sandbox-only.
- Do not connect the development stack to a live payment gateway or store card data.
- Payment records represent test transactions and must be clearly labeled in the UI, API responses, and exports.
- Refunds are recorded as explicit reversing entries with an audit event.
- A production payment integration requires separate procurement, PCI scope review, reconciliation, and failover design.

## Safe development data

- Use synthetic or fully de-identified data in development and demonstrations.
- Never copy production patient data into the local compose stack.
- Treat screenshots, logs, exports, and support bundles as sensitive material.
- Report suspected clinical data errors to the system owner and responsible clinician before using the record for care.

## Change control

Any feature that affects clinical content, calculation, ordering, dispensing, or result release requires clinical review, documented test cases, traceable requirements, and a rollback plan before release.
