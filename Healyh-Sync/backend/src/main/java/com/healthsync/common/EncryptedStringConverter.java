package com.healthsync.common;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class EncryptedStringConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return com.healthsync.security.EncryptionHolder.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return com.healthsync.security.EncryptionHolder.decrypt(dbData);
    }
}
