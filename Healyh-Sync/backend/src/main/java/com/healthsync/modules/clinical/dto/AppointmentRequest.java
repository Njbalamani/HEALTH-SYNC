package com.healthsync.modules.clinical.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentRequest(
        @NotNull UUID patientId,
        @NotNull UUID doctorId,
        UUID departmentId,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime,
        String reason
) {
}
