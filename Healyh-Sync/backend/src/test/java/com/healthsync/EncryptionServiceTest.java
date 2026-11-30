package com.healthsync;

import com.healthsync.security.EncryptionService;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EncryptionServiceTest {

    private final EncryptionService service = new EncryptionService(
            Base64.getEncoder().encodeToString("01234567890123456789012345678901".getBytes(StandardCharsets.UTF_8)));

    @Test
    void encryptsAndDecryptsSensitiveValue() {
        String encrypted = service.encrypt("987-65-4321");
        assertNotEquals("987-65-4321", encrypted);
        assertEquals("987-65-4321", service.decrypt(encrypted));
    }

    @Test
    void usesRandomInitializationVector() {
        assertNotEquals(service.encrypt("same-value"), service.encrypt("same-value"));
    }

    @Test
    void preservesNullValues() {
        assertNull(service.encrypt(null));
        assertNull(service.decrypt(null));
    }
}
