package com.healthsync.modules.clinical.service;

import com.healthsync.common.ApiException;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.clinical.dto.AppointmentRequest;
import com.healthsync.modules.clinical.dto.AppointmentResponse;
import com.healthsync.modules.clinical.entity.Appointment;
import com.healthsync.modules.clinical.entity.Department;
import com.healthsync.modules.clinical.entity.Doctor;
import com.healthsync.modules.clinical.repository.AppointmentRepository;
import com.healthsync.modules.clinical.repository.DepartmentRepository;
import com.healthsync.modules.clinical.repository.DoctorRepository;
import com.healthsync.modules.notifications.entity.Notification;
import com.healthsync.modules.notifications.service.NotificationService;
import com.healthsync.modules.patient.entity.Patient;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.security.SecurityUtils;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final List<Appointment.Status> NON_BLOCKING_STATUSES =
            List.of(Appointment.Status.CANCELLED, Appointment.Status.NO_SHOW);

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<AppointmentResponse> list(UUID patientId, UUID doctorId, LocalDateTime from, LocalDateTime to) {
        List<Appointment> appointments;
        if (patientId != null) {
            securityUtils.requirePatientAccess(patientId);
            appointments = appointmentRepository.findByPatientIdOrderByStartTimeDesc(patientId);
        } else if (doctorId != null) {
            appointments = appointmentRepository.findByDoctorIdAndStartTimeBetween(doctorId,
                    from == null ? LocalDateTime.now().minusYears(1) : from,
                    to == null ? LocalDateTime.now().plusYears(1) : to);
        } else if (from != null && to != null) {
            appointments = appointmentRepository.findByStartTimeBetween(from, to);
        } else {
            appointments = appointmentRepository.findAll();
        }
        return appointments.stream().map(AppointmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse get(UUID id) {
        Appointment appointment = findAppointment(id);
        securityUtils.requirePatientAccess(appointment.getPatient().getId());
        return AppointmentResponse.from(appointment);
    }

    @Auditable(action = "APPOINTMENT_CREATE", entityType = "APPOINTMENT")
    @Transactional
    public AppointmentResponse create(AppointmentRequest request) {
        securityUtils.requirePatientAccess(request.patientId());
        validateTime(request.startTime(), request.endTime());
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> ApiException.notFound("Patient not found"));
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> ApiException.notFound("Doctor not found"));
        ensureNoConflict(doctor.getId(), request.startTime(), request.endTime(), null);
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDepartment(resolveDepartment(request.departmentId(), doctor));
        appointment.setStartTime(request.startTime());
        appointment.setEndTime(request.endTime());
        appointment.setReason(request.reason());
        appointment.setStatus(Appointment.Status.CONFIRMED);
        appointment.setCreatedBy(securityUtils.currentUserId());
        Appointment saved = appointmentRepository.save(appointment);
        notifyPatient(patient, "Appointment confirmed",
                "Appointment with " + doctor.getFirstName() + " " + doctor.getLastName()
                        + " is scheduled for " + request.startTime(), saved.getId());
        return AppointmentResponse.from(saved);
    }

    @Auditable(action = "APPOINTMENT_RESCHEDULE", entityType = "APPOINTMENT")
    @Transactional
    public AppointmentResponse reschedule(UUID id, AppointmentRequest request) {
        Appointment appointment = findAppointment(id);
        securityUtils.requirePatientAccess(appointment.getPatient().getId());
        validateTime(request.startTime(), request.endTime());
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> ApiException.notFound("Doctor not found"));
        ensureNoConflict(doctor.getId(), request.startTime(), request.endTime(), id);
        appointment.setDoctor(doctor);
        appointment.setDepartment(resolveDepartment(request.departmentId(), doctor));
        appointment.setStartTime(request.startTime());
        appointment.setEndTime(request.endTime());
        appointment.setReason(request.reason());
        appointment.setStatus(Appointment.Status.CONFIRMED);
        Appointment saved = appointmentRepository.save(appointment);
        notifyPatient(appointment.getPatient(), "Appointment rescheduled",
                "Your appointment has been moved to " + request.startTime(), saved.getId());
        return AppointmentResponse.from(saved);
    }

    @Auditable(action = "APPOINTMENT_CANCEL", entityType = "APPOINTMENT")
    @Transactional
    public AppointmentResponse cancel(UUID id, String reason) {
        Appointment appointment = findAppointment(id);
        securityUtils.requirePatientAccess(appointment.getPatient().getId());
        appointment.setStatus(Appointment.Status.CANCELLED);
        appointment.setCancellationReason(reason);
        appointment.setCancelledAt(LocalDateTime.now());
        Appointment saved = appointmentRepository.save(appointment);
        notifyPatient(appointment.getPatient(), "Appointment cancelled",
                "Your appointment scheduled for " + appointment.getStartTime() + " was cancelled", saved.getId());
        return AppointmentResponse.from(saved);
    }

    @Transactional
    public AppointmentResponse updateStatus(UUID id, Appointment.Status status) {
        securityUtils.requireAnyRole(com.healthsync.modules.identity.entity.Role.DOCTOR,
                com.healthsync.modules.identity.entity.Role.NURSE,
                com.healthsync.modules.identity.entity.Role.RECEPTIONIST,
                com.healthsync.modules.identity.entity.Role.HOSPITAL_ADMIN,
                com.healthsync.modules.identity.entity.Role.SUPER_ADMIN);
        Appointment appointment = findAppointment(id);
        appointment.setStatus(status);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    private Appointment findAppointment(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Appointment not found"));
    }

    private void validateTime(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw ApiException.badRequest("End time must be after start time");
        }
        if (start.isBefore(LocalDateTime.now().minusMinutes(5))) {
            throw ApiException.badRequest("Appointments cannot be booked in the past");
        }
    }

    private void ensureNoConflict(UUID doctorId, LocalDateTime start, LocalDateTime end, UUID excludeId) {
        if (appointmentRepository.hasConflict(doctorId, start, end, NON_BLOCKING_STATUSES, excludeId)) {
            throw ApiException.conflict("The doctor already has an overlapping appointment");
        }
    }

    private Department resolveDepartment(UUID departmentId, Doctor doctor) {
        if (departmentId != null) {
            return departmentRepository.findById(departmentId)
                    .orElseThrow(() -> ApiException.notFound("Department not found"));
        }
        return doctor.getDepartment();
    }

    private void notifyPatient(Patient patient, String title, String message, UUID appointmentId) {
        String recipient = patient.getEmail();
        if (recipient == null || recipient.isBlank() && patient.getUserId() == null) {
            recipient = securityUtils.currentUser().getEmail();
        }
        if (recipient != null && !recipient.isBlank()) {
            notificationService.create(recipient, Notification.Type.APPOINTMENT, title, message, appointmentId,
                    "/appointments/" + appointmentId);
        }
    }
}
