package com.healthsync.modules.laboratory.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.laboratory.service.LaboratoryService;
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
@RequestMapping("/api/v1/laboratory")
@RequiredArgsConstructor
public class LaboratoryController {

    private final LaboratoryService laboratoryService;

    @GetMapping("/tests")
    public ApiResponse<List<Map<String, Object>>> tests() {
        return ApiResponse.ok(laboratoryService.tests());
    }

    @PostMapping("/tests")
    public ApiResponse<Map<String, Object>> createTest(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(laboratoryService.createTest(body));
    }

    @GetMapping("/requests")
    public ApiResponse<List<Map<String, Object>>> requests(@RequestParam(required = false) UUID patientId) {
        return ApiResponse.ok(laboratoryService.requests(patientId));
    }

    @GetMapping("/requests/{id}")
    public ApiResponse<Map<String, Object>> getRequest(@PathVariable UUID id) {
        return ApiResponse.ok(laboratoryService.getRequest(id));
    }

    @PostMapping("/requests")
    public ApiResponse<Map<String, Object>> createRequest(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(laboratoryService.createRequest(body));
    }

    @PatchMapping("/requests/{id}/collect")
    public ApiResponse<Map<String, Object>> collectSample(@PathVariable UUID id) {
        return ApiResponse.ok("Sample collected", laboratoryService.collectSample(id));
    }

    @PostMapping("/results")
    public ApiResponse<Map<String, Object>> enterResult(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(laboratoryService.enterResult(body));
    }

    @PatchMapping("/results/{id}/approve")
    public ApiResponse<Map<String, Object>> approveResult(@PathVariable UUID id) {
        return ApiResponse.ok("Result approved", laboratoryService.approveResult(id));
    }

    @GetMapping("/results")
    public ApiResponse<List<Map<String, Object>>> results() {
        return ApiResponse.ok(laboratoryService.results());
    }
}
