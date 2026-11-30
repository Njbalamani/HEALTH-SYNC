package com.healthsync.modules.clinical.service;

import com.healthsync.common.ApiException;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.clinical.dto.DepartmentRequest;
import com.healthsync.modules.clinical.dto.DoctorRequest;
import com.healthsync.modules.clinical.dto.DoctorResponse;
import com.healthsync.modules.clinical.entity.Department;
import com.healthsync.modules.clinical.entity.Doctor;
import com.healthsync.modules.clinical.repository.DepartmentRepository;
import com.healthsync.modules.clinical.repository.DoctorRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.identity.repository.UserRepository;
import com.healthsync.security.SecurityUtils;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<DoctorResponse> list() {
        return doctorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse get(UUID id) {
        return toResponse(findDoctor(id));
    }

    @Auditable(action = "DOCTOR_CREATE", entityType = "DOCTOR")
    @Transactional
    public DoctorResponse create(DoctorRequest request) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN, Role.RECEPTIONIST);
        if (doctorRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw ApiException.conflict("License number already exists");
        }
        Doctor doctor = new Doctor();
        apply(doctor, request);
        return toResponse(doctorRepository.save(doctor));
    }

    @Auditable(action = "DOCTOR_UPDATE", entityType = "DOCTOR")
    @Transactional
    public DoctorResponse update(UUID id, DoctorRequest request) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN, Role.RECEPTIONIST);
        Doctor doctor = findDoctor(id);
        apply(doctor, request);
        return toResponse(doctorRepository.save(doctor));
    }

    @Transactional
    public DoctorResponse setAvailability(UUID id, boolean available) {
        Doctor doctor = findDoctor(id);
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN, Role.DOCTOR);
        doctor.setAvailable(available);
        return toResponse(doctorRepository.save(doctor));
    }

    @Transactional(readOnly = true)
    public List<Department> departments() {
        return departmentRepository.findAll();
    }

    @Transactional
    public Department createDepartment(DepartmentRequest request) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        if (departmentRepository.existsByCode(request.code())) {
            throw ApiException.conflict("Department code already exists");
        }
        Department department = new Department();
        department.setCode(request.code());
        department.setName(request.name());
        department.setDescription(request.description());
        department.setActive(request.active());
        return departmentRepository.save(department);
    }

    private Doctor findDoctor(UUID id) {
        return doctorRepository.findById(id).orElseThrow(() -> ApiException.notFound("Doctor not found"));
    }

    private void apply(Doctor doctor, DoctorRequest request) {
        doctor.setDepartment(request.departmentId() == null ? null : departmentRepository
                .findById(request.departmentId()).orElseThrow(() -> ApiException.notFound("Department not found")));
        doctor.setFirstName(request.firstName());
        doctor.setLastName(request.lastName());
        doctor.setEmail(request.email());
        doctor.setPhone(request.phone());
        doctor.setSpecialization(request.specialization());
        doctor.setLicenseNumber(request.licenseNumber());
        doctor.setYearsExperience(request.yearsExperience());
        doctor.setConsultationFee(request.consultationFee());
        doctor.setAvailable(request.available());
        doctor.setBio(request.bio());
        if (request.userId() != null) {
            doctor.setUser(userRepository.findById(request.userId())
                    .orElseThrow(() -> ApiException.notFound("User not found")));
        }
    }

    private DoctorResponse toResponse(Doctor doctor) {
        return DoctorResponse.from(doctor);
    }
}
