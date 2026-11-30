package com.healthsync.modules.laboratory.service;

import com.healthsync.common.ApiException;
import com.healthsync.common.NumberGenerator;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.clinical.repository.DoctorRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.notifications.entity.Notification;
import com.healthsync.modules.notifications.service.NotificationService;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.security.SecurityUtils;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LaboratoryService {

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneOffset.UTC);

    private final com.healthsync.modules.laboratory.repository.LaboratoryTestRepository testRepository;
    private final com.healthsync.modules.laboratory.repository.LaboratoryTestRequestRepository requestRepository;
    private final com.healthsync.modules.laboratory.repository.LaboratoryResultRepository resultRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> tests() {
        return testRepository.findAll().stream().map(test -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", test.getId());
            map.put("code", test.getCode());
            map.put("name", test.getName());
            map.put("category", test.getCategory());
            map.put("sampleType", test.getSampleType());
            map.put("price", test.getPrice());
            map.put("turnaroundHours", test.getTurnaroundHours());
            map.put("active", test.isActive());
            return map;
        }).toList();
    }

    @Transactional
    public Map<String, Object> createTest(Map<String, Object> body) {
        requireLabAdmin();
        if (testRepository.existsByCode(required(body, "code"))) {
            throw ApiException.conflict("Test code already exists");
        }
        com.healthsync.modules.laboratory.entity.LaboratoryTest test =
                new com.healthsync.modules.laboratory.entity.LaboratoryTest();
        test.setCode(required(body, "code"));
        test.setName(required(body, "name"));
        test.setCategory(required(body, "category"));
        test.setSampleType((String) body.get("sampleType"));
        Object price = body.get("price");
        if (price != null) {
            test.setPrice(new java.math.BigDecimal(price.toString()));
        }
        Object hours = body.get("turnaroundHours");
        if (hours != null) {
            test.setTurnaroundHours(Integer.parseInt(hours.toString()));
        }
        var saved = testRepository.save(test);
        return Map.of("id", saved.getId(), "code", saved.getCode(), "name", saved.getName());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> requests(UUID patientId) {
        List<com.healthsync.modules.laboratory.entity.LaboratoryTestRequest> requests = patientId == null
                ? requestRepository.findAll()
                : requestRepository.findByPatientIdOrderByRequestedAtDesc(requireAccessiblePatient(patientId));
        return requests.stream().map(this::toMap).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getRequest(UUID id) {
        return toMap(findRequest(id));
    }

    @Auditable(action = "LAB_REQUEST_CREATE", entityType = "LABORATORY_TEST_REQUEST")
    @Transactional
    public Map<String, Object> createRequest(Map<String, Object> body) {
        securityUtils.requireAnyRole(Role.DOCTOR, Role.NURSE, Role.RECEPTIONIST,
                Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        UUID patientId = resolvePatientId(body);
        securityUtils.requirePatientAccess(patientId);
        String number;
        do {
            number = NumberGenerator.generate("LAB");
        } while (requestRepository.existsByRequestNumber(number));
        var request = new com.healthsync.modules.laboratory.entity.LaboratoryTestRequest();
        request.setRequestNumber(number);
        request.setPatient(patientRepository.findById(patientId)
                .orElseThrow(() -> ApiException.notFound("Patient not found")));
        Object doctorId = body.get("doctorId");
        if (doctorId == null && body.get("orderedBy") != null) {
            doctorId = findDoctorIdByName(body.get("orderedBy"));
        }
        if (doctorId != null) {
            request.setDoctor(doctorRepository.findById(uuid(doctorId))
                    .orElseThrow(() -> ApiException.notFound("Doctor not found")));
        }
        request.setTest(testRepository.findById(resolveTestId(body))
                .orElseThrow(() -> ApiException.notFound("Laboratory test not found")));
        request.setRequestedBy(securityUtils.currentUser());
        request.setPriority(priorityValue(body.get("priority")));
        if (body.get("status") != null) {
            request.setStatus(statusValue(body.get("status")));
        }
        request.setSampleType((String) body.get("sampleType"));
        request.setNotes((String) body.get("notes"));
        Instant requestedAt = requestedAtValue(body.get("requestedAt"));
        request.setRequestedAt(requestedAt == null ? Instant.now() : requestedAt);
        var saved = requestRepository.save(request);
        notifyPatient(saved, "Laboratory request received",
                "Request " + saved.getRequestNumber() + " has been registered");
        return toMap(saved);
    }

    @Transactional
    public Map<String, Object> collectSample(UUID id) {
        requireLabStaff();
        var request = findRequest(id);
        request.setStatus(com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status.SAMPLE_COLLECTED);
        request.setSampleCollectedAt(Instant.now());
        requestRepository.save(request);
        notifyPatient(request, "Sample collected", "Sample for " + request.getTest().getName() + " was collected");
        return toMap(request);
    }

    @Auditable(action = "LAB_RESULT_ENTRY", entityType = "LABORATORY_RESULT")
    @Transactional
    public Map<String, Object> enterResult(Map<String, Object> body) {
        requireLabStaff();
        var request = findRequest(uuid(body.get("requestId")));
        var result = resultRepository.findByRequestId(request.getId()).orElseGet(
                com.healthsync.modules.laboratory.entity.LaboratoryResult::new);
        result.setRequest(request);
        result.setResultValue(required(body, "resultValue"));
        result.setReferenceRange((String) body.get("referenceRange"));
        result.setInterpretation((String) body.get("interpretation"));
        result.setEnteredBy(securityUtils.currentUser());
        result.setEnteredAt(Instant.now());
        Object status = body.get("status");
        result.setStatus(status == null
                ? com.healthsync.modules.laboratory.entity.LaboratoryResult.ResultStatus.PRELIMINARY
                : com.healthsync.modules.laboratory.entity.LaboratoryResult.ResultStatus.valueOf(status.toString()));
        var saved = resultRepository.save(result);
        request.setStatus(com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status.RESULT_READY);
        requestRepository.save(request);
        notifyPatient(request, "Laboratory result available",
                "Result for " + request.getTest().getName() + " is ready for review");
        return toResultMap(saved);
    }

    @Auditable(action = "LAB_RESULT_APPROVE", entityType = "LABORATORY_RESULT")
    @Transactional
    public Map<String, Object> approveResult(UUID id) {
        securityUtils.requireAnyRole(Role.DOCTOR, Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        var result = resultRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Laboratory result not found"));
        result.setStatus(com.healthsync.modules.laboratory.entity.LaboratoryResult.ResultStatus.APPROVED);
        result.setApprovedBy(securityUtils.currentUser());
        result.setApprovedAt(Instant.now());
        var saved = resultRepository.save(result);
        var request = result.getRequest();
        request.setStatus(com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status.APPROVED);
        requestRepository.save(request);
        notifyPatient(request, "Laboratory result approved",
                "Result for " + request.getTest().getName() + " has been approved");
        return toResultMap(saved);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> results() {
        return resultRepository.findAll().stream().map(this::toResultMap).toList();
    }

    private UUID requireAccessiblePatient(UUID patientId) {
        securityUtils.requirePatientAccess(patientId);
        return patientId;
    }

    private com.healthsync.modules.laboratory.entity.LaboratoryTestRequest findRequest(UUID id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Laboratory request not found"));
    }

    private void requireLabStaff() {
        securityUtils.requireAnyRole(Role.NURSE, Role.DOCTOR, Role.PHARMACIST,
                Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
    }

    private void requireLabAdmin() {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN, Role.DOCTOR);
    }

    private void notifyPatient(com.healthsync.modules.laboratory.entity.LaboratoryTestRequest request,
                               String title, String message) {
        String recipient = request.getPatient().getEmail();
        if (recipient == null || recipient.isBlank()) {
            recipient = securityUtils.currentUser().getEmail();
        }
        notificationService.create(recipient, Notification.Type.LABORATORY, title, message, request.getId(),
                "/laboratory");
    }

    private Map<String, Object> toMap(com.healthsync.modules.laboratory.entity.LaboratoryTestRequest request) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", request.getId());
        map.put("requestNumber", request.getRequestNumber());
        map.put("patientId", request.getPatient().getId());
        map.put("patientName", request.getPatient().getFirstName() + " " + request.getPatient().getLastName());
        map.put("testId", request.getTest().getId());
        map.put("testName", request.getTest().getName());
        String status = statusLabel(request.getStatus());
        String priority = priorityLabel(request.getPriority());
        map.put("status", status);
        map.put("statusDisplay", status);
        map.put("statusCode", request.getStatus() == null ? null : request.getStatus().name());
        map.put("priority", priority);
        map.put("priorityDisplay", priority);
        map.put("priorityCode", request.getPriority() == null ? null : request.getPriority().name());
        map.put("orderedBy", orderedBy(request));
        map.put("sampleType", request.getSampleType());
        map.put("sampleCollectedAt", request.getSampleCollectedAt());
        map.put("requestedAt", request.getRequestedAt());
        map.put("requestedAtDisplay", formatInstant(request.getRequestedAt()));
        map.put("resultDue", resultDue(request));
        return map;
    }

    private String statusLabel(com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case REQUESTED -> "Scheduled";
            case SAMPLE_COLLECTED -> "Sample Collected";
            case IN_PROGRESS -> "In Progress";
            case RESULT_READY, APPROVED -> "Completed";
            case CANCELLED -> "Cancelled";
        };
    }

    private String priorityLabel(com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Priority priority) {
        if (priority == null) {
            return null;
        }
        return switch (priority) {
            case ROUTINE -> "Routine";
            case URGENT, STAT -> "Urgent";
        };
    }

    private String orderedBy(com.healthsync.modules.laboratory.entity.LaboratoryTestRequest request) {
        if (request.getDoctor() != null) {
            String name = fullName(request.getDoctor().getFirstName(), request.getDoctor().getLastName());
            return name == null || name.isBlank() ? null : "Dr. " + name;
        }
        if (request.getRequestedBy() != null) {
            String name = request.getRequestedBy().getFullName();
            return name == null || name.isBlank() ? null : name;
        }
        return null;
    }

    private String resultDue(com.healthsync.modules.laboratory.entity.LaboratoryTestRequest request) {
        if (request.getRequestedAt() == null || request.getTest() == null
                || request.getTest().getTurnaroundHours() == null) {
            return null;
        }
        return formatInstant(request.getRequestedAt()
                .plus(request.getTest().getTurnaroundHours(), ChronoUnit.HOURS));
    }

    private String formatInstant(Instant value) {
        return value == null ? null : DISPLAY_FORMATTER.format(value);
    }

    private String fullName(String firstName, String lastName) {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        if (first.isEmpty()) {
            return last.isEmpty() ? null : last;
        }
        return last.isEmpty() ? first : first + " " + last;
    }

    private UUID resolvePatientId(Map<String, Object> body) {
        Object patientId = body.get("patientId");
        if (patientId != null) {
            return uuid(patientId);
        }
        Object patientName = body.get("patientName");
        if (patientName == null || patientName.toString().isBlank()) {
            throw ApiException.badRequest("Identifier is required");
        }
        String name = patientName.toString().trim();
        var matches = patientRepository.findAll().stream()
                .filter(patient -> name.equalsIgnoreCase(
                        fullName(patient.getFirstName(), patient.getLastName())))
                .toList();
        if (matches.size() != 1) {
            throw ApiException.badRequest("Patient name is ambiguous or not found");
        }
        return matches.get(0).getId();
    }

    private UUID resolveTestId(Map<String, Object> body) {
        Object testId = body.get("testId");
        if (testId != null) {
            return uuid(testId);
        }
        Object testName = body.get("testName");
        if (testName == null || testName.toString().isBlank()) {
            throw ApiException.badRequest("Identifier is required");
        }
        String name = testName.toString().trim();
        var matches = testRepository.findAll().stream()
                .filter(test -> name.equalsIgnoreCase(test.getName()))
                .toList();
        if (matches.size() != 1) {
            throw ApiException.badRequest("Laboratory test name is ambiguous or not found");
        }
        return matches.get(0).getId();
    }

    private UUID findDoctorIdByName(Object value) {
        String name = value.toString().trim().replaceFirst("(?i)^dr\\.?\\s+", "");
        var matches = doctorRepository.findAll().stream()
                .filter(doctor -> name.equalsIgnoreCase(
                        fullName(doctor.getFirstName(), doctor.getLastName())))
                .toList();
        return matches.size() == 1 ? matches.get(0).getId() : null;
    }

    private com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Priority priorityValue(Object value) {
        if (value == null) {
            return com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Priority.ROUTINE;
        }
        String label = value.toString().trim();
        try {
            return com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Priority
                    .valueOf(label.toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return switch (label.toLowerCase()) {
                case "routine" -> com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Priority.ROUTINE;
                case "urgent", "stat" -> com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Priority.URGENT;
                default -> throw ApiException.badRequest("Invalid priority");
            };
        }
    }

    private com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status statusValue(Object value) {
        String label = value.toString().trim();
        try {
            return com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status
                    .valueOf(label.toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return switch (label.toLowerCase()) {
                case "scheduled" -> com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status.REQUESTED;
                case "sample collected" -> com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status.SAMPLE_COLLECTED;
                case "in progress" -> com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status.IN_PROGRESS;
                case "completed" -> com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status.RESULT_READY;
                case "cancelled" -> com.healthsync.modules.laboratory.entity.LaboratoryTestRequest.Status.CANCELLED;
                default -> throw ApiException.badRequest("Invalid status");
            };
        }
    }

    private Instant requestedAtValue(Object value) {
        if (value == null) {
            return null;
        }
        String label = value.toString().trim();
        try {
            return Instant.parse(label);
        } catch (IllegalArgumentException ignored) {
            try {
                return LocalDateTime.parse(label.replace(' ', 'T')).toInstant(ZoneOffset.UTC);
            } catch (IllegalArgumentException exception) {
                throw ApiException.badRequest("Invalid requestedAt");
            }
        }
    }

    private Map<String, Object> toResultMap(com.healthsync.modules.laboratory.entity.LaboratoryResult result) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", result.getId());
        map.put("requestId", result.getRequest().getId());
        map.put("requestNumber", result.getRequest().getRequestNumber());
        map.put("resultValue", result.getResultValue());
        map.put("referenceRange", result.getReferenceRange());
        map.put("interpretation", result.getInterpretation());
        map.put("status", result.getStatus().name());
        map.put("enteredAt", result.getEnteredAt());
        map.put("approvedAt", result.getApprovedAt());
        return map;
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
