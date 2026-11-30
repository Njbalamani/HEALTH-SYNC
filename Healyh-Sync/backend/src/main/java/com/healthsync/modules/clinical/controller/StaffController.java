package com.healthsync.modules.clinical.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.clinical.service.StaffService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.ok(staffService.list());
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(staffService.create(body));
    }

    @PatchMapping("/{id}")
    public ApiResponse<Map<String, Object>> update(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok("Staff updated", staffService.update(id, body));
    }

    @GetMapping("/schedules")
    public ApiResponse<List<Map<String, Object>>> schedules() {
        return ApiResponse.ok(staffService.schedules());
    }

    @PostMapping("/schedules")
    public ApiResponse<Map<String, Object>> createSchedule(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(staffService.createSchedule(body));
    }

    @GetMapping("/shifts")
    public ApiResponse<List<Map<String, Object>>> shifts(
            @RequestParam UUID staffId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ApiResponse.ok(staffService.shifts(staffId, from, to));
    }

    @PostMapping("/shifts")
    public ApiResponse<Map<String, Object>> createShift(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(staffService.createShift(body));
    }

    @GetMapping("/leaves")
    public ApiResponse<List<Map<String, Object>>> leaves() {
        return ApiResponse.ok(staffService.leaves());
    }

    @PostMapping("/leaves")
    public ApiResponse<Map<String, Object>> createLeave(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(staffService.createLeave(body));
    }

    @PatchMapping("/leaves/{id}/approve")
    public ApiResponse<Map<String, Object>> approveLeave(@PathVariable UUID id, @RequestParam String status) {
        return ApiResponse.ok("Leave request updated", staffService.approveLeave(id, status));
    }
}
