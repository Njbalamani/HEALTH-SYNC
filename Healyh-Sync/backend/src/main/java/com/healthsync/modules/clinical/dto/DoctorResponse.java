package com.healthsync.modules.clinical.dto;

import com.healthsync.modules.clinical.entity.Doctor;
import java.math.BigDecimal;
import java.util.UUID;

public record DoctorResponse(
        UUID id,
        UUID departmentId,
        String departmentName,
        String firstName,
        String lastName,
        String email,
        String specialization,
        String licenseNumber,
        Integer yearsExperience,
        BigDecimal consultationFee,
        boolean available,
        String bio,
        String name,
        String specialty,
        String department,
        String phone,
        String status,
        int experienceYears
) {

    public static DoctorResponse from(Doctor doctor) {
        String departmentName = doctor.getDepartment() == null ? "-" : doctor.getDepartment().getName();
        String fullName = "Dr. " + doctor.getFirstName() + " " + doctor.getLastName();
        return new DoctorResponse(
                doctor.getId(),
                doctor.getDepartment() == null ? null : doctor.getDepartment().getId(),
                departmentName,
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getEmail(),
                doctor.getSpecialization(),
                doctor.getLicenseNumber(),
                doctor.getYearsExperience(),
                doctor.getConsultationFee(),
                doctor.isAvailable(),
                doctor.getBio(),
                fullName,
                doctor.getSpecialization(),
                departmentName,
                doctor.getPhone(),
                doctor.isAvailable() ? "Available" : "On Leave",
                doctor.getYearsExperience() == null ? 0 : doctor.getYearsExperience());
    }
}
