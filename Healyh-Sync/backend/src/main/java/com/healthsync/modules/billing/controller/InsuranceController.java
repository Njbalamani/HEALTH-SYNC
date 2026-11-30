package com.healthsync.modules.billing.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.billing.service.InsuranceService;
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
@RequestMapping("/api/v1/insurance")
@RequiredArgsConstructor
public class InsuranceController {

    private final InsuranceService insuranceService;

    @GetMapping("/policies")
    public ApiResponse<List<Map<String, Object>>> policies(@RequestParam(required = false) UUID patientId) {
        return ApiResponse.ok(insuranceService.policies(patientId));
    }

    @PostMapping("/policies")
    public ApiResponse<Map<String, Object>> createPolicy(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(insuranceService.createPolicy(body));
    }

    @GetMapping("/claims")
    public ApiResponse<List<Map<String, Object>>> claims(@RequestParam(required = false) UUID patientId) {
        return ApiResponse.ok(insuranceService.claims(patientId));
    }

    @PostMapping("/claims")
    public ApiResponse<Map<String, Object>> createClaim(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(insuranceService.createClaim(body));
    }

    @PatchMapping("/claims/{id}")
    public ApiResponse<Map<String, Object>> updateClaim(@PathVariable UUID id,
                                                        @RequestParam String status,
                                                        @RequestParam(required = false) String approvedAmount,
                                                        @RequestParam(required = false) String rejectionReason) {
        return ApiResponse.ok("Claim updated", insuranceService.updateClaim(id, status, approvedAmount, rejectionReason));
    }
}
