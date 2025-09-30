package com.challenge.visa.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Base64;

@Configuration
public class CryptoConfig {
    @Bean
    public AesGcmCrypto aesGcmCrypto(
            @Value("${crypto.master-key-base64}") String b64key,
            @Value("${crypto.key-version:1}") int version
    ) {
        byte[] key = Base64.getDecoder().decode(b64key);
        if (key.length != 32) throw new IllegalArgumentException("MASTER_KEY precisa ter 32 bytes (AES-256).");

        AesGcmCrypto crypto = new AesGcmCrypto((byte) version, key);
        EncryptedStringConverter.setCrypto(crypto);
        return crypto;
    }
}
