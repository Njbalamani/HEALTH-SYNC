package com.healthsync.modules.billing.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.billing.service.BillingService;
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
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    @GetMapping("/invoices")
    public ApiResponse<List<Map<String, Object>>> invoices(@RequestParam(required = false) UUID patientId) {
        return ApiResponse.ok(billingService.invoices(patientId));
    }

    @GetMapping("/invoices/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable UUID id) {
        return ApiResponse.ok(billingService.get(id));
    }

    @PostMapping("/invoices")
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(billingService.create(body));
    }

    @PostMapping("/payments")
    public ApiResponse<Map<String, Object>> recordPayment(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(billingService.recordPayment(body));
    }

    @GetMapping("/payments")
    public ApiResponse<List<Map<String, Object>>> payments(@RequestParam(required = false) UUID patientId) {
        return ApiResponse.ok(billingService.payments(patientId));
    }
}
