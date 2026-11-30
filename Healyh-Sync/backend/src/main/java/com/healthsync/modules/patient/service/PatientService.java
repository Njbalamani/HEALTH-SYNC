package com.healthsync.modules.patient.service;

import com.healthsync.common.ApiException;
import com.healthsync.common.NumberGenerator;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.inpatient.entity.Admission;
import com.healthsync.modules.inpatient.repository.AdmissionRepository;
import com.healthsync.modules.patient.dto.PatientDocumentResponse;
import com.healthsync.modules.patient.dto.PatientRequest;
import com.healthsync.modules.patient.dto.PatientResponse;
import com.healthsync.modules.patient.entity.Patient;
import com.healthsync.modules.patient.entity.PatientDocument;
import com.healthsync.modules.patient.repository.PatientDocumentRepository;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.security.SecurityUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PatientService {

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "png", "jpg", "jpeg", "doc", "docx");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf", "image/png", "image/jpeg", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

    private final PatientRepository patientRepository;
    private final PatientDocumentRepository documentRepository;
    private final AdmissionRepository admissionRepository;
    private final SecurityUtils securityUtils;
    private final Path storageRoot;

    public PatientService(PatientRepository patientRepository,
                          PatientDocumentRepository documentRepository,
                          AdmissionRepository admissionRepository,
                          SecurityUtils securityUtils,
                          @Value("${healthsync.storage.documents}") String storageDirectory) {
        this.patientRepository = patientRepository;
        this.documentRepository = documentRepository;
        this.admissionRepository = admissionRepository;
        this.securityUtils = securityUtils;
        this.storageRoot = Paths.get(storageDirectory).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> list(String term, Pageable pageable) {
        if (securityUtils.hasAnyRole(Role.PATIENT)) {
            UUID patientId = securityUtils.currentUser().getPatientId();
            if (patientId == null) {
                return List.of();
            }
            Patient patient = patientRepository.findById(patientId).orElse(null);
            return patient == null ? List.of() : List.of(toResponse(patient));
        }
        Page<Patient> patients = term == null || term.isBlank()
                ? patientRepository.findAll(pageable)
                : patientRepository.search(term.trim(), pageable);
        return patients.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PatientResponse get(UUID id) {
        securityUtils.requirePatientAccess(id);
        return toResponse(findPatient(id));
    }

    @Auditable(action = "PATIENT_CREATE", entityType = "PATIENT")
    @Transactional
    public PatientResponse create(PatientRequest request) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN, Role.RECEPTIONIST, Role.NURSE);
        Patient patient = new Patient();
        apply(patient, request);
        patient.setMrn(generateMrn());
        return toResponse(patientRepository.save(patient));
    }

    @Auditable(action = "PATIENT_UPDATE", entityType = "PATIENT")
    @Transactional
    public PatientResponse update(UUID id, PatientRequest request) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN, Role.RECEPTIONIST, Role.NURSE);
        Patient patient = findPatient(id);
        apply(patient, request);
        return toResponse(patientRepository.save(patient));
    }

    @Transactional
    public void deactivate(UUID id) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        Patient patient = findPatient(id);
        patient.setActive(false);
        patientRepository.save(patient);
    }

    @Transactional(readOnly = true)
    public List<PatientDocumentResponse> documents(UUID patientId) {
        securityUtils.requirePatientAccess(patientId);
        return documentRepository.findByPatientIdOrderByCreatedAtDesc(patientId).stream()
                .map(this::toDocumentResponse)
                .toList();
    }

    @Auditable(action = "PATIENT_DOCUMENT_UPLOAD", entityType = "PATIENT_DOCUMENT")
    @Transactional
    public PatientDocumentResponse upload(UUID patientId, MultipartFile file, String category) {
        securityUtils.requirePatientAccess(patientId);
        Patient patient = findPatient(patientId);
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("File is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw ApiException.badRequest("Unsupported file type");
        }
        String extension = extractExtension(file.getOriginalFilename());
        String storedName = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(storageRoot);
            Path target = storageRoot.resolve(storedName).normalize();
            if (!target.startsWith(storageRoot)) {
                throw ApiException.badRequest("Invalid storage path");
            }
            try (var input = file.getInputStream()) {
                Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
            }
            PatientDocument document = new PatientDocument();
            document.setPatient(patient);
            document.setUploadedBy(securityUtils.currentUser());
            document.setOriginalName(sanitizeFileName(file.getOriginalFilename()));
            document.setStoredName(storedName);
            document.setContentType(contentType);
            document.setSizeBytes(file.getSize());
            document.setCategory(category);
            document.setStoragePath(target.toString());
            return toDocumentResponse(documentRepository.save(document));
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to store document");
        }
    }

    @Transactional(readOnly = true)
    public DocumentDownload download(UUID patientId, UUID documentId) {
        securityUtils.requirePatientAccess(patientId);
        PatientDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> ApiException.notFound("Document not found"));
        if (!document.getPatient().getId().equals(patientId)) {
            throw ApiException.notFound("Document not found");
        }
        Path path = Paths.get(document.getStoragePath()).toAbsolutePath().normalize();
        if (!path.startsWith(storageRoot) || !Files.exists(path)) {
            throw ApiException.notFound("Stored document is unavailable");
        }
        try {
            return new DocumentDownload(document.getOriginalName(), document.getContentType(), Files.readAllBytes(path));
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read document");
        }
    }

    private Patient findPatient(UUID id) {
        return patientRepository.findById(id).orElseThrow(() -> ApiException.notFound("Patient not found"));
    }

    private PatientResponse toResponse(Patient patient) {
        List<Admission> admissions = admissionRepository.findByPatientIdOrderByAdmittedAtDesc(patient.getId());
        Admission active = admissions.stream()
                .filter(admission -> admission.getStatus() == Admission.Status.ACTIVE)
                .findFirst()
                .orElse(null);
        Admission latest = admissions.isEmpty() ? null : admissions.get(0);
        return PatientResponse.from(patient, patientStatus(active, latest), activeWard(active), admittedAt(active));
    }

    private String patientStatus(Admission active, Admission latest) {
        if (active == null) {
            return latest != null && latest.getStatus() == Admission.Status.DISCHARGED ? "Discharged" : null;
        }
        String reason = active.getReason();
        if (reason != null && reason.toLowerCase(Locale.ROOT).contains("observation")) {
            return "Observation";
        }
        return "Admitted";
    }

    private String activeWard(Admission active) {
        if (active == null || active.getBed() == null || active.getBed().getWard() == null) {
            return null;
        }
        String ward = active.getBed().getWard().getName();
        if (ward == null) {
            return null;
        }
        return "Intensive Care Unit".equalsIgnoreCase(ward) ? "Critical Care" : ward;
    }

    private String admittedAt(Admission active) {
        if (active == null || active.getAdmittedAt() == null) {
            return null;
        }
        return active.getAdmittedAt().toLocalDate().toString();
    }

    private String generateMrn() {
        String mrn;
        do {
            mrn = NumberGenerator.generate("MRN");
        } while (patientRepository.existsByMrn(mrn));
        return mrn;
    }

    private void apply(Patient patient, PatientRequest request) {
        patient.setFirstName(request.firstName());
        patient.setLastName(request.lastName());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        patient.setNationalId(request.nationalId());
        patient.setPhone(request.phone());
        patient.setEmail(request.email());
        patient.setAddressLine(request.addressLine());
        patient.setCity(request.city());
        patient.setState(request.state());
        patient.setPostalCode(request.postalCode());
        patient.setCountry(request.country());
        patient.setEmergencyContactName(request.emergencyContactName());
        patient.setEmergencyContactPhone(request.emergencyContactPhone());
        patient.setBloodType(request.bloodType() == null ? Patient.BloodType.UNKNOWN : request.bloodType());
        if (request.userId() != null) {
            patient.setUserId(request.userId());
        }
    }

    private String extractExtension(String originalName) {
        String safeName = sanitizeFileName(originalName);
        int dot = safeName.lastIndexOf('.');
        if (dot < 0 || dot == safeName.length() - 1) {
            throw ApiException.badRequest("File extension is required");
        }
        String extension = safeName.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw ApiException.badRequest("Unsupported file extension");
        }
        return extension;
    }

    private String sanitizeFileName(String originalName) {
        String name = originalName == null ? "document" : originalName.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1);
        String sanitized = name.replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isEmpty() ? "document" : sanitized;
    }

    private PatientDocumentResponse toDocumentResponse(PatientDocument document) {
        return new PatientDocumentResponse(document.getId(), document.getPatient().getId(),
                document.getOriginalName(), document.getContentType(), document.getSizeBytes(),
                document.getCategory(), document.getCreatedAt());
    }

    public record DocumentDownload(String fileName, String contentType, byte[] bytes) {
    }
}
