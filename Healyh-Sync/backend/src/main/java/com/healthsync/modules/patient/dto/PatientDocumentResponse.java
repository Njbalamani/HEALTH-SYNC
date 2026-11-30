package com.healthsync.modules.patient.dto;

import java.time.Instant;
import java.util.UUID;

public record PatientDocumentResponse(
        UUID id,
        UUID patientId,
        String originalName,
        String contentType,
        long sizeBytes,
        String category,
        Instant createdAt
) {
}
