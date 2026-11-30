package com.healthsync.modules.clinical.dto;

import com.healthsync.modules.clinical.entity.Appointment;
import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID patientId,
        String patientName,
        UUID doctorId,
        String doctorName,
        UUID departmentId,
        String departmentName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String reason,
        Appointment.Status statusCode,
        String status,
        String date,
        String time,
        String department,
        String type,
        String notes
) {

    public static AppointmentResponse from(Appointment appointment) {
        String patientName = appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName();
        String doctorName = appointment.getDoctor().getFirstName() + " " + appointment.getDoctor().getLastName();
        String departmentName = appointment.getDepartment() == null ? "-" : appointment.getDepartment().getName();
        String date = appointment.getStartTime() == null ? "-" : appointment.getStartTime().toLocalDate().toString();
        String time = appointment.getStartTime() == null ? "-" : appointment.getStartTime().toLocalTime().toString();
        return new AppointmentResponse(
                appointment.getId(), appointment.getPatient().getId(), patientName,
                appointment.getDoctor().getId(), doctorName,
                appointment.getDepartment() == null ? null : appointment.getDepartment().getId(),
                departmentName, appointment.getStartTime(), appointment.getEndTime(),
                appointment.getReason(), appointment.getStatus(), statusLabel(appointment.getStatus()),
                date, time, departmentName, "Consultation", appointment.getReason());
    }

    private static String statusLabel(Appointment.Status status) {
        if (status == null) {
            return "Confirmed";
        }
        return switch (status) {
            case REQUESTED, CONFIRMED -> "Confirmed";
            case IN_PROGRESS -> "In Progress";
            case COMPLETED -> "Completed";
            case CANCELLED, NO_SHOW -> "Cancelled";
        };
    }
}
