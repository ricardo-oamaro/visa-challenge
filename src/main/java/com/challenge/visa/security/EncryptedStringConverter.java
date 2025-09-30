package com.challenge.visa.security;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String> {
    private static AesGcmCrypto CRYPTO; // set via setter estático no @Configuration

    public static void setCrypto(AesGcmCrypto crypto) { CRYPTO = crypto; }

    @Override public String convertToDatabaseColumn(String attribute) {
        return attribute == null ? null : CRYPTO.encrypt(attribute);
    }
    @Override public String convertToEntityAttribute(String dbData) {
        return dbData == null ? null : CRYPTO.decrypt(dbData);
    }
}
