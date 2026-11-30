package com.healthsync.modules.clinical.dto;

import com.healthsync.modules.clinical.entity.MedicalRecord;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

public record MedicalRecordResponse(
        UUID id,
        UUID patientId,
        UUID doctorId,
        UUID appointmentId,
        MedicalRecord.RecordType recordType,
        LocalDateTime visitDate,
        String clinicalNotes,
        String observations,
        String treatmentPlan,
        String patientName,
        String recordNumber,
        String clinician,
        String department,
        String summary,
        String status
) {

    public static MedicalRecordResponse from(MedicalRecord record) {
        return new MedicalRecordResponse(record.getId(), record.getPatient().getId(),
                record.getDoctor() == null ? null : record.getDoctor().getId(),
                record.getAppointment() == null ? null : record.getAppointment().getId(),
                record.getRecordType(), record.getVisitDate(), record.getClinicalNotes(),
                record.getObservations(), record.getTreatmentPlan(), patientName(record),
                recordNumber(record), clinician(record), departmentName(record),
                record.getClinicalNotes(), statusLabel(record.getRecordType()));
    }

    private static String patientName(MedicalRecord record) {
        if (record.getPatient() == null) {
            return "-";
        }
        return record.getPatient().getFirstName() + " " + record.getPatient().getLastName();
    }

    private static String recordNumber(MedicalRecord record) {
        if (record.getId() == null) {
            return "-";
        }
        return record.getId().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
    }

    private static String clinician(MedicalRecord record) {
        if (record.getDoctor() != null) {
            return "Dr. " + record.getDoctor().getFirstName() + " " + record.getDoctor().getLastName();
        }
        if (record.getCreatedByUser() != null) {
            return record.getCreatedByUser().getFullName();
        }
        return "System";
    }

    private static String departmentName(MedicalRecord record) {
        return record.getDepartment() == null ? "-" : record.getDepartment().getName();
    }

    private static String statusLabel(MedicalRecord.RecordType recordType) {
        if (recordType == null) {
            return "Draft";
        }
        return switch (recordType) {
            case ENCOUNTER -> "Draft";
            case OBSERVATION, FOLLOW_UP -> "Pending";
            case CLINICAL_NOTE, TREATMENT -> "Signed";
        };
    }
}
