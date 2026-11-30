package com.healthsync;

import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.identity.entity.User;
import com.healthsync.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private final JwtService service = new JwtService(
            Base64.getEncoder().encodeToString("abcdefghijklmnopqrstuvwxyz123456".getBytes(StandardCharsets.UTF_8)), 30);

    @Test
    void generatesValidAccessToken() {
        User user = new User();
        user.setEmail("doctor@healthsync.local");
        user.setFullName("Dr. Morgan Lee");
        user.setRoles(Set.of(Role.DOCTOR));
        String token = service.generateAccessToken(user);
        assertTrue(service.isValid(token));
        assertEquals("doctor@healthsync.local", service.extractEmail(token));
    }

    @Test
    void rejectsMalformedToken() {
        assertFalse(service.isValid("not-a-jwt"));
    }
}
