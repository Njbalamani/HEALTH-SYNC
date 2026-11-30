package com.healthsync.modules.clinical.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.clinical.dto.MedicalRecordRequest;
import com.healthsync.modules.clinical.dto.MedicalRecordResponse;
import com.healthsync.modules.clinical.service.MedicalRecordService;
import com.healthsync.modules.clinical.entity.Diagnosis;
import com.healthsync.modules.clinical.entity.Medication;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/medical-records")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list(@RequestParam(required = false) UUID patientId) {
        return ApiResponse.ok(medicalRecordService.list(patientId));
    }

    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> summary(@RequestParam UUID patientId) {
        return ApiResponse.ok(medicalRecordService.summary(patientId));
    }

    @PostMapping
    public ApiResponse<MedicalRecordResponse> create(@Valid @RequestBody MedicalRecordRequest request) {
        return ApiResponse.created(medicalRecordService.create(request));
    }

    @PostMapping("/{id}/diagnoses")
    public ApiResponse<Diagnosis> addDiagnosis(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        return ApiResponse.created(medicalRecordService.addDiagnosis(id, body));
    }

    @PostMapping("/{id}/medications")
    public ApiResponse<Medication> addMedication(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        return ApiResponse.created(medicalRecordService.addMedication(id, body));
    }
}
