package com.healthsync.modules.clinical.dto;

import com.healthsync.modules.clinical.entity.MedicalRecord;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public record MedicalRecordRequest(
        @NotNull UUID patientId,
        UUID doctorId,
        UUID departmentId,
        UUID appointmentId,
        MedicalRecord.RecordType recordType,
        @NotNull LocalDateTime visitDate,
        String clinicalNotes,
        String observations,
        String treatmentPlan
) {
}
