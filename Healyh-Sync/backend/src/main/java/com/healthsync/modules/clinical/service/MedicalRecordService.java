package com.healthsync.modules.clinical.service;

import com.healthsync.common.ApiException;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.clinical.dto.MedicalRecordRequest;
import com.healthsync.modules.clinical.dto.MedicalRecordResponse;
import com.healthsync.modules.clinical.entity.Appointment;
import com.healthsync.modules.clinical.entity.Department;
import com.healthsync.modules.clinical.entity.Diagnosis;
import com.healthsync.modules.clinical.entity.Doctor;
import com.healthsync.modules.clinical.entity.Medication;
import com.healthsync.modules.clinical.entity.MedicalRecord;
import com.healthsync.modules.clinical.repository.AppointmentRepository;
import com.healthsync.modules.clinical.repository.DepartmentRepository;
import com.healthsync.modules.clinical.repository.DiagnosisRepository;
import com.healthsync.modules.clinical.repository.DoctorRepository;
import com.healthsync.modules.clinical.repository.MedicalRecordRepository;
import com.healthsync.modules.clinical.repository.MedicationRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.identity.repository.UserRepository;
import com.healthsync.modules.laboratory.repository.LaboratoryResultRepository;
import com.healthsync.modules.patient.entity.Patient;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.security.SecurityUtils;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final MedicationRepository medicationRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final LaboratoryResultRepository laboratoryResultRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public Map<String, Object> summary(UUID patientId) {
        securityUtils.requirePatientAccess(patientId);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("patientId", patientId);
        summary.put("records", medicalRecordRepository.findByPatientIdOrderByVisitDateDesc(patientId).stream()
                .map(MedicalRecordResponse::from).toList());
        summary.put("diagnoses", diagnosisRepository.findByPatientIdOrderByDiagnosedAtDesc(patientId));
        summary.put("medications", medicationRepository.findByPatientIdOrderByCreatedAtDesc(patientId));
        summary.put("labReports", laboratoryResultRepository.findByRequestPatientIdOrderByCreatedAtDesc(patientId));
        return summary;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(UUID patientId) {
        UUID effectivePatientId = patientId;
        if (effectivePatientId == null && securityUtils.hasAnyRole(Role.PATIENT)) {
            effectivePatientId = securityUtils.currentUser().getPatientId();
        }
        List<MedicalRecord> records = effectivePatientId == null
                ? medicalRecordRepository.findAll()
                : medicalRecordRepository.findByPatientIdOrderByVisitDateDesc(requireAccessiblePatient(effectivePatientId));
        return records.stream().map(record -> {
            MedicalRecordResponse response = MedicalRecordResponse.from(record);
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", response.id());
            map.put("patientId", response.patientId());
            map.put("patientName", response.patientName());
            map.put("recordNumber", response.recordNumber());
            map.put("visitDate", response.visitDate());
            map.put("clinician", response.clinician());
            map.put("department", response.department());
            map.put("summary", response.summary());
            map.put("status", response.status());
            return map;
        }).toList();
    }

    private UUID requireAccessiblePatient(UUID patientId) {
        securityUtils.requirePatientAccess(patientId);
        return patientId;
    }

    @Auditable(action = "MEDICAL_RECORD_CREATE", entityType = "MEDICAL_RECORD")
    @Transactional
    public MedicalRecordResponse create(MedicalRecordRequest request) {
        requireClinicalRole();
        securityUtils.requirePatientAccess(request.patientId());
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> ApiException.notFound("Patient not found"));
        MedicalRecord record = new MedicalRecord();
        record.setPatient(patient);
        if (request.doctorId() != null) {
            record.setDoctor(doctorRepository.findById(request.doctorId())
                    .orElseThrow(() -> ApiException.notFound("Doctor not found")));
        }
        if (request.departmentId() != null) {
            record.setDepartment(departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> ApiException.notFound("Department not found")));
        }
        if (request.appointmentId() != null) {
            Appointment appointment = appointmentRepository.findById(request.appointmentId())
                    .orElseThrow(() -> ApiException.notFound("Appointment not found"));
            record.setAppointment(appointment);
        }
        record.setCreatedByUser(userRepository.findById(securityUtils.currentUserId()).orElse(null));
        record.setRecordType(request.recordType() == null ? MedicalRecord.RecordType.ENCOUNTER : request.recordType());
        record.setVisitDate(request.visitDate());
        record.setClinicalNotes(request.clinicalNotes());
        record.setObservations(request.observations());
        record.setTreatmentPlan(request.treatmentPlan());
        return MedicalRecordResponse.from(medicalRecordRepository.save(record));
    }

    @Auditable(action = "DIAGNOSIS_ADD", entityType = "DIAGNOSIS")
    @Transactional
    public Diagnosis addDiagnosis(UUID recordId, Map<String, Object> body) {
        requireClinicalRole();
        MedicalRecord record = findRecord(recordId);
        securityUtils.requirePatientAccess(record.getPatient().getId());
        String description = required(body, "description");
        Diagnosis diagnosis = new Diagnosis();
        diagnosis.setMedicalRecord(record);
        diagnosis.setPatient(record.getPatient());
        diagnosis.setDescription(description);
        Object code = body.get("code");
        if (code != null) {
            diagnosis.setCode(code.toString());
        }
        Object status = body.get("status");
        diagnosis.setStatus(status == null ? Diagnosis.Status.SUSPECTED : Diagnosis.Status.valueOf(status.toString()));
        diagnosis.setDiagnosedAt(LocalDateTime.now());
        diagnosis.setDiagnosedBy(userRepository.findById(securityUtils.currentUserId()).orElse(null));
        return diagnosisRepository.save(diagnosis);
    }

    @Auditable(action = "MEDICATION_ADD", entityType = "MEDICATION")
    @Transactional
    public Medication addMedication(UUID recordId, Map<String, Object> body) {
        requireClinicalRole();
        MedicalRecord record = findRecord(recordId);
        securityUtils.requirePatientAccess(record.getPatient().getId());
        Medication medication = new Medication();
        medication.setMedicalRecord(record);
        medication.setPatient(record.getPatient());
        medication.setDrugName(required(body, "drugName"));
        medication.setDosage((String) body.get("dosage"));
        medication.setFrequency((String) body.get("frequency"));
        medication.setRoute((String) body.get("route"));
        Object startDate = body.get("startDate");
        if (startDate != null) {
            medication.setStartDate(LocalDate.parse(startDate.toString()));
        }
        Object endDate = body.get("endDate");
        if (endDate != null) {
            medication.setEndDate(LocalDate.parse(endDate.toString()));
        }
        medication.setNotes((String) body.get("notes"));
        medication.setPrescribedBy(userRepository.findById(securityUtils.currentUserId()).orElse(null));
        return medicationRepository.save(medication);
    }

    private MedicalRecord findRecord(UUID id) {
        return medicalRecordRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Medical record not found"));
    }

    private void requireClinicalRole() {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN, Role.DOCTOR, Role.NURSE);
    }

    private String required(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || value.toString().isBlank()) {
            throw ApiException.badRequest(key + " is required");
        }
        return value.toString();
    }
}
