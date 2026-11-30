package com.healthsync.security;

import com.healthsync.modules.identity.entity.User;
import com.healthsync.modules.identity.repository.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new com.healthsync.common.ApiException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new com.healthsync.common.ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    public UUID currentUserId() {
        return currentUser().getId();
    }

    public boolean hasAnyRole(com.healthsync.modules.identity.entity.Role... roles) {
        User user = currentUser();
        for (com.healthsync.modules.identity.entity.Role role : roles) {
            if (user.getRoles().contains(role)) {
                return true;
            }
        }
        return false;
    }

    public void requireAnyRole(com.healthsync.modules.identity.entity.Role... roles) {
        if (!hasAnyRole(roles)) {
            throw com.healthsync.common.ApiException.forbidden("Insufficient role privileges");
        }
    }

    public void requirePatientAccess(UUID patientId) {
        User user = currentUser();
        if (user.getRoles().stream().anyMatch(role -> role != com.healthsync.modules.identity.entity.Role.PATIENT)) {
            return;
        }
        if (user.getPatientId() != null && user.getPatientId().equals(patientId)) {
            return;
        }
        throw com.healthsync.common.ApiException.forbidden("Patient record access is restricted");
    }
}
