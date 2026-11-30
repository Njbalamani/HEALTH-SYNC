package com.healthsync.common;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;

public final class NumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private NumberGenerator() {
    }

    public static String generate(String prefix) {
        byte[] bytes = new byte[5];
        RANDOM.nextBytes(bytes);
        return prefix + "-" + Instant.now().getEpochSecond() + "-" + HexFormat.of().withUpperCase().formatHex(bytes);
    }
}
