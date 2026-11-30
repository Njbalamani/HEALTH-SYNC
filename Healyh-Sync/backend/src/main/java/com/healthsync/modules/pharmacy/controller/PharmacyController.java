package com.healthsync.modules.pharmacy.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.pharmacy.service.PharmacyService;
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
@RequestMapping("/api/v1/pharmacy")
@RequiredArgsConstructor
public class PharmacyController {

    private final PharmacyService pharmacyService;

    @GetMapping("/inventory")
    public ApiResponse<List<Map<String, Object>>> inventory() {
        return ApiResponse.ok(pharmacyService.inventory());
    }

    @GetMapping("/inventory/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable UUID id) {
        return ApiResponse.ok(pharmacyService.get(id));
    }

    @PostMapping("/inventory")
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(pharmacyService.create(body));
    }

    @PatchMapping("/inventory/{id}")
    public ApiResponse<Map<String, Object>> update(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok("Inventory updated", pharmacyService.update(id, body));
    }

    @PatchMapping("/inventory/{id}/stock")
    public ApiResponse<Map<String, Object>> adjustStock(@PathVariable UUID id, @RequestParam int delta) {
        return ApiResponse.ok("Stock adjusted", pharmacyService.adjustStock(id, delta));
    }

    @GetMapping("/reorder-alerts")
    public ApiResponse<List<Map<String, Object>>> reorderAlerts() {
        return ApiResponse.ok(pharmacyService.reorderAlerts());
    }

    @GetMapping("/expiring-batches")
    public ApiResponse<List<Map<String, Object>>> expiringBatches(@RequestParam(defaultValue = "30") int days) {
        return ApiResponse.ok(pharmacyService.expiringBatches(days));
    }

    @PostMapping("/batches")
    public ApiResponse<Map<String, Object>> createBatch(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(pharmacyService.createBatch(body));
    }

    @PostMapping("/prescriptions")
    public ApiResponse<Map<String, Object>> createPrescription(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(pharmacyService.createPrescription(body));
    }

    @PostMapping("/dispense")
    public ApiResponse<Map<String, Object>> dispense(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(pharmacyService.dispense(body));
    }

    @GetMapping("/dispensing-history")
    public ApiResponse<List<Map<String, Object>>> dispensingHistory(@RequestParam UUID patientId) {
        return ApiResponse.ok(pharmacyService.dispensingHistory(patientId));
    }
}
