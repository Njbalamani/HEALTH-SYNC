package com.healthsync.modules.clinical.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record DoctorRequest(
        UUID departmentId,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @Email String email,
        String phone,
        @NotBlank String specialization,
        @NotBlank String licenseNumber,
        Integer yearsExperience,
        BigDecimal consultationFee,
        boolean available,
        String bio,
        UUID userId
) {
}
