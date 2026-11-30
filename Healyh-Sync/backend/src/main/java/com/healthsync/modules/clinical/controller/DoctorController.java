package com.healthsync.modules.clinical.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.clinical.dto.DepartmentRequest;
import com.healthsync.modules.clinical.dto.DoctorRequest;
import com.healthsync.modules.clinical.dto.DoctorResponse;
import com.healthsync.modules.clinical.entity.Department;
import com.healthsync.modules.clinical.service.DoctorService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    public ApiResponse<List<DoctorResponse>> list() {
        return ApiResponse.ok(doctorService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<DoctorResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(doctorService.get(id));
    }

    @PostMapping
    public ApiResponse<DoctorResponse> create(@Valid @RequestBody DoctorRequest request) {
        return ApiResponse.created(doctorService.create(request));
    }

    @PatchMapping("/{id}")
    public ApiResponse<DoctorResponse> update(@PathVariable UUID id, @Valid @RequestBody DoctorRequest request) {
        return ApiResponse.ok("Doctor updated", doctorService.update(id, request));
    }

    @PatchMapping("/{id}/availability")
    public ApiResponse<DoctorResponse> availability(@PathVariable UUID id, @RequestParam boolean available) {
        return ApiResponse.ok("Availability updated", doctorService.setAvailability(id, available));
    }

    @GetMapping("/departments")
    public ApiResponse<List<Department>> departments() {
        return ApiResponse.ok(doctorService.departments());
    }

    @PostMapping("/departments")
    public ApiResponse<Department> createDepartment(@Valid @RequestBody DepartmentRequest request) {
        return ApiResponse.created(doctorService.createDepartment(request));
    }
}
