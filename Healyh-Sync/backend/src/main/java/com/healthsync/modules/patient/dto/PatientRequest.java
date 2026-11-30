package com.healthsync.modules.patient.dto;

import com.healthsync.modules.patient.entity.Patient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record PatientRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull LocalDate dateOfBirth,
        @NotNull Patient.Gender gender,
        String nationalId,
        String phone,
        @Email String email,
        String addressLine,
        String city,
        String state,
        String postalCode,
        String country,
        String emergencyContactName,
        String emergencyContactPhone,
        Patient.BloodType bloodType,
        UUID userId
) {
}
