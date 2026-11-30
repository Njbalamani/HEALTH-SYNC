package com.healthsync.modules.inpatient.service;

import com.healthsync.common.ApiException;
import com.healthsync.common.NumberGenerator;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.clinical.entity.Department;
import com.healthsync.modules.clinical.repository.DepartmentRepository;
import com.healthsync.modules.clinical.repository.DoctorRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.inpatient.entity.Admission;
import com.healthsync.modules.inpatient.entity.Discharge;
import com.healthsync.modules.inpatient.entity.HospitalBed;
import com.healthsync.modules.inpatient.entity.HospitalWard;
import com.healthsync.modules.inpatient.repository.AdmissionRepository;
import com.healthsync.modules.inpatient.repository.DischargeRepository;
import com.healthsync.modules.inpatient.repository.HospitalBedRepository;
import com.healthsync.modules.inpatient.repository.HospitalWardRepository;
import com.healthsync.modules.patient.entity.Patient;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.security.SecurityUtils;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BedService {

    private final HospitalWardRepository wardRepository;
    private final HospitalBedRepository bedRepository;
    private final AdmissionRepository admissionRepository;
    private final DischargeRepository dischargeRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> wards() {
        return wardRepository.findAll().stream().map(this::toWardMap).toList();
    }

    @Transactional
    public Map<String, Object> createWard(Map<String, Object> body) {
        requireManager();
        String name = required(body, "name");
        Object codeValue = body.get("code");
        String code = blank(codeValue) ? generateWardCode() : codeValue.toString();
        if (wardRepository.existsByCode(code)) {
            throw ApiException.conflict("Ward code already exists");
        }
        Object totalBeds = body.get("totalBeds");
        if (blank(totalBeds)) {
            totalBeds = body.get("capacity");
        }
        HospitalWard ward = new HospitalWard();
        ward.setCode(code);
        ward.setName(name);
        ward.setFloor((String) body.get("floor"));
        ward.setDepartment(department(body.get("department")));
        ward.setCapacity(intValue(totalBeds, 0));
        Object status = body.get("status");
        ward.setActive(blank(status) || !"Maintenance".equalsIgnoreCase(status.toString().trim()));
        return toWardMap(wardRepository.save(ward));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> beds(UUID wardId, HospitalBed.BedStatus status) {
        List<HospitalBed> beds = wardId == null
                ? bedRepository.findAll()
                : bedRepository.findByWardId(wardId);
        return beds.stream()
                .filter(bed -> status == null || bed.getStatus() == status)
                .map(this::toMap).toList();
    }

    @Transactional
    public Map<String, Object> createBed(Map<String, Object> body) {
        requireManager();
        HospitalBed bed = new HospitalBed();
        bed.setWard(ward(body.get("wardId"), body.get("ward")));
        bed.setBedNumber(required(body, "bedNumber"));
        Object type = body.get("type");
        if (blank(type)) {
            type = body.get("bedType");
        }
        bed.setBedType(bedType(type));
        bed.setStatus(HospitalBed.BedStatus.AVAILABLE);
        return toMap(bedRepository.save(bed));
    }

    @Auditable(action = "ADMISSION_CREATE", entityType = "ADMISSION")
    @Transactional
    public Map<String, Object> admit(Map<String, Object> body) {
        requireManager();
        UUID bedId = uuid(body.get("bedId"));
        HospitalBed bed = bedRepository.findByIdForUpdate(bedId)
                .orElseThrow(() -> ApiException.notFound("Bed not found"));
        if (bed.getStatus() != HospitalBed.BedStatus.AVAILABLE || !bed.isActive()) {
            throw ApiException.conflict("Bed is not available");
        }
        String number;
        do {
            number = NumberGenerator.generate("ADM");
        } while (admissionRepository.existsByAdmissionNumber(number));
        Admission admission = new Admission();
        admission.setAdmissionNumber(number);
        admission.setPatient(patientRepository.findById(uuid(body.get("patientId")))
                .orElseThrow(() -> ApiException.notFound("Patient not found")));
        admission.setBed(bed);
        Object doctorId = body.get("doctorId");
        if (doctorId != null) {
            admission.setDoctor(doctorRepository.findById(uuid(doctorId))
                    .orElseThrow(() -> ApiException.notFound("Doctor not found")));
        }
        admission.setReason((String) body.get("reason"));
        admission.setAdmittedAt(LocalDateTime.now());
        Admission saved = admissionRepository.save(admission);
        bed.setStatus(HospitalBed.BedStatus.OCCUPIED);
        bedRepository.save(bed);
        return toMap(saved);
    }

    @Auditable(action = "DISCHARGE_CREATE", entityType = "DISCHARGE")
    @Transactional
    public Map<String, Object> discharge(UUID admissionId, Map<String, Object> body) {
        requireManager();
        Admission admission = admissionRepository.findById(admissionId)
                .orElseThrow(() -> ApiException.notFound("Admission not found"));
        if (admission.getStatus() != Admission.Status.ACTIVE) {
            throw ApiException.badRequest("Admission is not active");
        }
        Discharge discharge = new Discharge();
        discharge.setAdmission(admission);
        discharge.setDischargedBy(securityUtils.currentUser());
        discharge.setDischargedAt(LocalDateTime.now());
        discharge.setDischargeSummary((String) body.get("dischargeSummary"));
        discharge.setFollowUpInstructions((String) body.get("followUpInstructions"));
        Discharge saved = dischargeRepository.save(discharge);
        admission.setStatus(Admission.Status.DISCHARGED);
        admissionRepository.save(admission);
        HospitalBed bed = admission.getBed();
        bed.setStatus(HospitalBed.BedStatus.AVAILABLE);
        bedRepository.save(bed);
        return Map.of("id", saved.getId(), "admissionId", admission.getId(), "dischargedAt", saved.getDischargedAt());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> admissions(UUID patientId) {
        List<Admission> admissions = patientId == null
                ? admissionRepository.findAll()
                : admissionRepository.findByPatientIdOrderByAdmittedAtDesc(requireAccessiblePatient(patientId));
        return admissions.stream().map(this::toMap).toList();
    }

    private UUID requireAccessiblePatient(UUID patientId) {
        securityUtils.requirePatientAccess(patientId);
        return patientId;
    }

    private void requireManager() {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN, Role.NURSE, Role.RECEPTIONIST);
    }

    private Map<String, Object> toWardMap(HospitalWard ward) {
        Integer capacity = ward.getCapacity() == null ? 0 : ward.getCapacity();
        long occupied = bedRepository.countByWardIdAndStatus(ward.getId(), HospitalBed.BedStatus.OCCUPIED);
        String department = ward.getDepartment() == null || ward.getDepartment().getName() == null
                ? "" : ward.getDepartment().getName();
        String status = wardStatus(ward.isActive(), capacity, occupied);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", ward.getId());
        map.put("code", ward.getCode());
        map.put("name", ward.getName());
        map.put("floor", ward.getFloor());
        map.put("capacity", capacity);
        map.put("active", ward.isActive());
        map.put("occupiedBeds", occupied);
        map.put("department", department);
        map.put("departmentName", department);
        map.put("totalBeds", capacity);
        map.put("status", status);
        map.put("statusDisplay", status);
        return map;
    }

    private Map<String, Object> toMap(HospitalBed bed) {
        String ward = wardDisplay(bed.getWard().getName());
        Admission active = admissionRepository.findFirstByBedIdAndStatusOrderByAdmittedAtDesc(
                bed.getId(), Admission.Status.ACTIVE).orElse(null);
        String bedStatus = bed.getStatus().name();
        String bedType = bed.getBedType().name();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", bed.getId());
        map.put("wardId", bed.getWard().getId());
        map.put("wardName", ward);
        map.put("bedNumber", bed.getBedNumber());
        map.put("bedType", bedType);
        map.put("status", bedStatusLabel(bed.getStatus()));
        map.put("active", bed.isActive());
        map.put("ward", ward);
        map.put("room", "");
        map.put("type", bedTypeLabel(bed.getBedType()));
        map.put("patientName", active == null ? "" : patientName(active.getPatient()));
        map.put("typeCode", bedType);
        map.put("statusCode", bedStatus);
        map.put("bedStatus", bedStatus);
        return map;
    }

    private Map<String, Object> toMap(Admission admission) {
        String ward = admission.getBed() == null || admission.getBed().getWard() == null
                ? "" : wardDisplay(admission.getBed().getWard().getName());
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", admission.getId());
        map.put("admissionNumber", admission.getAdmissionNumber());
        map.put("patientId", admission.getPatient().getId());
        map.put("patientName", patientName(admission.getPatient()));
        map.put("bedId", admission.getBed().getId());
        map.put("bedNumber", admission.getBed().getBedNumber());
        map.put("status", admission.getStatus().name());
        map.put("admittedAt", admission.getAdmittedAt());
        map.put("reason", admission.getReason());
        map.put("ward", ward);
        map.put("room", "");
        map.put("type", bedTypeLabel(admission.getBed().getBedType()));
        map.put("statusDisplay", admissionStatusLabel(admission.getStatus()));
        return map;
    }

    private String wardStatus(boolean active, int totalBeds, long occupiedBeds) {
        if (!active) {
            return "Maintenance";
        }
        if (totalBeds > 0 && occupiedBeds * 100L >= totalBeds * 80L) {
            return "High Occupancy";
        }
        return "Operational";
    }

    private String bedStatusLabel(HospitalBed.BedStatus status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case AVAILABLE -> "Available";
            case OCCUPIED -> "Occupied";
            case RESERVED -> "Reserved";
            case MAINTENANCE -> "Maintenance";
        };
    }

    private String bedTypeLabel(HospitalBed.BedType type) {
        if (type == null) {
            return "";
        }
        return switch (type) {
            case STANDARD -> "Standard";
            case PRIVATE -> "Private";
            case SEMI_PRIVATE -> "Semi Private";
            case ICU -> "Monitoring";
            case EMERGENCY -> "Observation";
            case PEDIATRIC -> "Pediatric";
            case MATERNITY -> "Maternity";
        };
    }

    private String admissionStatusLabel(Admission.Status status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case ACTIVE -> "Admitted";
            case DISCHARGED -> "Discharged";
            case CANCELLED -> "Cancelled";
        };
    }

    private HospitalBed.BedType bedType(Object value) {
        if (blank(value)) {
            return HospitalBed.BedType.STANDARD;
        }
        String type = value.toString().trim().toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
        return switch (type) {
            case "STANDARD" -> HospitalBed.BedType.STANDARD;
            case "PRIVATE" -> HospitalBed.BedType.PRIVATE;
            case "SEMI_PRIVATE" -> HospitalBed.BedType.SEMI_PRIVATE;
            case "MONITORING", "ICU" -> HospitalBed.BedType.ICU;
            case "OBSERVATION", "EMERGENCY" -> HospitalBed.BedType.EMERGENCY;
            case "PEDIATRIC" -> HospitalBed.BedType.PEDIATRIC;
            case "MATERNITY" -> HospitalBed.BedType.MATERNITY;
            default -> throw ApiException.badRequest("Unsupported bed type");
        };
    }

    private HospitalWard ward(Object wardId, Object wardName) {
        if (!blank(wardId)) {
            return wardRepository.findById(uuid(wardId))
                    .orElseThrow(() -> ApiException.notFound("Ward not found"));
        }
        if (!blank(wardName)) {
            String name = wardName.toString().trim();
            return wardRepository.findAll().stream()
                    .filter(candidate -> name.equalsIgnoreCase(candidate.getName())
                            || name.equalsIgnoreCase(wardDisplay(candidate.getName())))
                    .findFirst()
                    .orElseThrow(() -> ApiException.notFound("Ward not found"));
        }
        throw ApiException.notFound("Ward not found");
    }

    private Department department(Object value) {
        if (blank(value)) {
            return null;
        }
        String name = value.toString().trim();
        return departmentRepository.findAll().stream()
                .filter(candidate -> name.equalsIgnoreCase(candidate.getName())
                        || name.equalsIgnoreCase(candidate.getCode()))
                .findFirst()
                .orElse(null);
    }

    private String generateWardCode() {
        String code;
        do {
            code = NumberGenerator.generate("WRD");
        } while (wardRepository.existsByCode(code));
        return code;
    }

    private int intValue(Object value, int fallback) {
        if (blank(value)) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private String patientName(Patient patient) {
        if (patient == null) {
            return "";
        }
        String first = patient.getFirstName() == null ? "" : patient.getFirstName();
        String last = patient.getLastName() == null ? "" : patient.getLastName();
        return (first + " " + last).trim();
    }

    private String wardDisplay(String ward) {
        if (ward == null) {
            return "";
        }
        return "Intensive Care Unit".equalsIgnoreCase(ward) ? "Critical Care" : ward;
    }

    private boolean blank(Object value) {
        return value == null || value.toString().isBlank();
    }

    private UUID uuid(Object value) {
        if (value == null) {
            throw ApiException.badRequest("Identifier is required");
        }
        try {
            return UUID.fromString(value.toString());
        } catch (IllegalArgumentException exception) {
            throw ApiException.badRequest("Invalid identifier");
        }
    }

    private String required(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || value.toString().isBlank()) {
            throw ApiException.badRequest(key + " is required");
        }
        return value.toString();
    }
}
