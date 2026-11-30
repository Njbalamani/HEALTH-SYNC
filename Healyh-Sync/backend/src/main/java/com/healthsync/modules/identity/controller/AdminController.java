package com.healthsync.modules.identity.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.audit.entity.AuditLog;
import com.healthsync.modules.audit.repository.AuditLogRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.identity.service.AdminService;
import com.healthsync.security.SecurityUtils;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final AuditLogRepository auditLogRepository;
    private final SecurityUtils securityUtils;

    @GetMapping("/users")
    public ApiResponse<List<Map<String, Object>>> users() {
        return ApiResponse.ok(adminService.users());
    }

    @PostMapping("/users")
    public ApiResponse<Map<String, Object>> createUser(@RequestBody Map<String, Object> body) {
        return ApiResponse.created(adminService.createUser(body));
    }

    @PatchMapping("/users/{id}/roles")
    public ApiResponse<Map<String, Object>> updateRoles(@PathVariable UUID id, @RequestBody List<String> roles) {
        return ApiResponse.ok("Roles updated", adminService.updateRoles(id, roles));
    }

    @PatchMapping("/users/{id}/status")
    public ApiResponse<Void> setStatus(@PathVariable UUID id, @RequestParam boolean enabled) {
        adminService.setEnabled(id, enabled);
        return ApiResponse.ok("User status updated", null);
    }

    @GetMapping("/audit-logs")
    public ApiResponse<List<Map<String, Object>>> auditLogs(Pageable pageable) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        return ApiResponse.ok(auditLogRepository.findAllByOrderByCreatedAtDesc(Pageable.unpaged()).stream()
                .map(this::toMap).toList());
    }

    private Map<String, Object> toMap(AuditLog log) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", log.getId());
        map.put("actor", log.getActorEmail() == null ? "system" : log.getActorEmail());
        map.put("action", log.getAction());
        map.put("resource", log.getEntityType() + (log.getEntityId() == null ? "" : "/" + log.getEntityId()));
        map.put("timestamp", log.getCreatedAt() == null ? "" : log.getCreatedAt().toString());
        map.put("status", "Success");
        map.put("ipAddress", log.getIpAddress() == null ? "-" : log.getIpAddress());
        return map;
    }
}
