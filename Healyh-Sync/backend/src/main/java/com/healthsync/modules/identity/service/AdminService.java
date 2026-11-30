package com.healthsync.modules.identity.service;

import com.healthsync.common.ApiException;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.identity.entity.RefreshToken;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.identity.entity.User;
import com.healthsync.modules.identity.repository.RefreshTokenRepository;
import com.healthsync.modules.identity.repository.UserRepository;
import com.healthsync.security.SecurityUtils;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> users() {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        return userRepository.findAll().stream().map(this::toMap).toList();
    }

    @Auditable(action = "USER_CREATE", entityType = "USER")
    @Transactional
    public Map<String, Object> createUser(Map<String, Object> body) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        String email = string(body, "email").toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw ApiException.conflict("Email is already registered");
        }
        User user = new User();
        user.setEmail(email);
        user.setFullName(string(body, "fullName"));
        user.setPasswordHash(passwordEncoder.encode(string(body, "password")));
        user.setRoles(parseRoles(body.get("roles")));
        user.setPhone((String) body.get("phone"));
        Object patientId = body.get("patientId");
        if (patientId != null) {
            user.setPatientId(UUID.fromString(patientId.toString()));
        }
        return toMap(userRepository.save(user));
    }

    @Auditable(action = "USER_ROLE_UPDATE", entityType = "USER")
    @Transactional
    public Map<String, Object> updateRoles(UUID id, List<String> roles) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        User user = userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        user.setRoles(parseRoles(roles));
        return toMap(userRepository.save(user));
    }

    @Transactional
    public void setEnabled(UUID id, boolean enabled) {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        User user = userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        user.setEnabled(enabled);
        if (!enabled) {
            refreshTokenRepository.deleteAllByUser(user);
        }
        userRepository.save(user);
    }

    private Set<Role> parseRoles(Object value) {
        if (value instanceof List<?> list) {
            return parseRoles(list.stream().map(Object::toString).toList());
        }
        if (value == null) {
            return new LinkedHashSet<>(Set.of(Role.PATIENT));
        }
        throw ApiException.badRequest("Invalid roles");
    }

    private Set<Role> parseRoles(List<String> roles) {
        if (roles == null || roles.isEmpty()) {
            throw ApiException.badRequest("At least one role is required");
        }
        Set<Role> parsed = new LinkedHashSet<>();
        for (String role : roles) {
            parsed.add(Role.valueOf(role.toUpperCase(Locale.ROOT)));
        }
        return parsed;
    }

    private Map<String, Object> toMap(User user) {
        Instant lastLogin = user.getRefreshTokens() == null ? null : user.getRefreshTokens().stream()
                .map(RefreshToken::getCreatedAt)
                .filter(Objects::nonNull)
                .max(Instant::compareTo)
                .orElse(null);
        String status;
        if (!user.isEnabled() || user.isAccountLocked()) {
            status = "Suspended";
        } else if (lastLogin == null) {
            status = "Invited";
        } else {
            status = "Active";
        }
        Instant lastActive = lastLogin == null ? user.getUpdatedAt() : lastLogin;
        Map<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("name", user.getFullName());
        map.put("email", user.getEmail());
        map.put("roles", user.getRoles().stream().map(Role::name).toList());
        map.put("status", status);
        map.put("lastActive", lastActive == null ? "-" : lastActive.toString());
        return map;
    }

    private String string(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || value.toString().isBlank()) {
            throw ApiException.badRequest(key + " is required");
        }
        return value.toString();
    }
}
