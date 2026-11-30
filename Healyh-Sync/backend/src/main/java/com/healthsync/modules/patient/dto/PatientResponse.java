package com.healthsync.modules.patient.dto;

import com.healthsync.modules.patient.entity.Patient;
import java.time.LocalDate;
import java.util.UUID;

public record PatientResponse(
        UUID id,
        String mrn,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String gender,
        String genderCode,
        String genderDisplay,
        String phone,
        String email,
        String addressLine,
        String city,
        String state,
        String postalCode,
        String country,
        String emergencyContactName,
        String emergencyContactPhone,
        Patient.BloodType bloodType,
        boolean active,
        String name,
        int age,
        String status,
        String statusDisplay,
        String accountStatus,
        String ward,
        String wardName,
        String admittedAt
) {

    public static PatientResponse from(Patient patient) {
        return from(patient, null, null, null);
    }

    public static PatientResponse from(Patient patient, String status, String ward, String admittedAt) {
        int age = patient.getDateOfBirth() == null ? 0
                : java.time.Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears();
        String genderLabel = genderLabel(patient.getGender());
        String genderCode = patient.getGender() == null ? null : patient.getGender().name();
        String statusValue = status == null || status.isBlank() ? null : status;
        String wardValue = ward == null || ward.isBlank() ? null : ward;
        String admittedAtValue = admittedAt == null || admittedAt.isBlank() ? null : admittedAt;
        return new PatientResponse(
                patient.getId(), patient.getMrn(), patient.getFirstName(), patient.getLastName(),
                patient.getDateOfBirth(), genderLabel, genderCode, genderLabel, patient.getPhone(), patient.getEmail(),
                patient.getAddressLine(), patient.getCity(), patient.getState(), patient.getPostalCode(),
                patient.getCountry(), patient.getEmergencyContactName(), patient.getEmergencyContactPhone(),
                patient.getBloodType(), patient.isActive(), fullName(patient), age,
                statusValue, statusValue, patient.isActive() ? "Active" : "Inactive",
                wardValue, wardValue, admittedAtValue);
    }

    private static String fullName(Patient patient) {
        String first = patient.getFirstName() == null ? "" : patient.getFirstName();
        String last = patient.getLastName() == null ? "" : patient.getLastName();
        return (first + " " + last).trim();
    }

    private static String genderLabel(Patient.Gender gender) {
        if (gender == null) {
            return "";
        }
        return switch (gender) {
            case MALE -> "Male";
            case FEMALE -> "Female";
            case OTHER -> "Other";
            case PREFER_NOT_TO_SAY -> "Prefer not to say";
        };
    }
}
