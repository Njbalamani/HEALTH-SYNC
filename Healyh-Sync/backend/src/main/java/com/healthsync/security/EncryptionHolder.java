package com.healthsync.security;

public final class EncryptionHolder {

    private static volatile EncryptionService service;

    private EncryptionHolder() {
    }

    public static void register(EncryptionService encryptionService) {
        service = encryptionService;
    }

    public static String encrypt(String value) {
        requireService();
        return service.encrypt(value);
    }

    public static String decrypt(String value) {
        requireService();
        return service.decrypt(value);
    }

    private static void requireService() {
        if (service == null) {
            throw new IllegalStateException("EncryptionService is not initialized");
        }
    }
}
