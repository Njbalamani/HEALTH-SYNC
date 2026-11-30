package com.healthsync.modules.inpatient.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.inpatient.entity.HospitalBed;
import com.healthsync.modules.inpatient.service.BedService;
import java.util.List;
import java.util.Map;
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
@RequestMapping("/api/v1/beds")
@RequiredArgsConstructor
public class BedController {

    private final BedService bedService;

    @GetMapping("/wards")
    public ApiResponse<List<Map<String, Object>>> wards() {
        return ApiResponse.ok(bedService.wards());
    }

    @PostMapping("/wards")
    public ApiResponse<Map<String, Object>> createWard(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(bedService.createWard(body));
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> beds(@RequestParam(required = false) UUID wardId,
                                                       @RequestParam(required = false) HospitalBed.BedStatus status) {
        return ApiResponse.ok(bedService.beds(wardId, status));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> createBed(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(bedService.createBed(body));
    }

    @PostMapping("/admissions")
    public ApiResponse<Map<String, Object>> admit(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(bedService.admit(body));
    }

    @PatchMapping("/admissions/{id}/discharge")
    public ApiResponse<Map<String, Object>> discharge(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok("Patient discharged", bedService.discharge(id, body));
    }

    @GetMapping("/admissions")
    public ApiResponse<List<Map<String, Object>>> admissions(@RequestParam(required = false) UUID patientId) {
        return ApiResponse.ok(bedService.admissions(patientId));
    }
}
