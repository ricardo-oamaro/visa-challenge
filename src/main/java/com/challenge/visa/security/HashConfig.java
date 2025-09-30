package com.challenge.visa.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HashConfig {
    @Bean
    public PanHash panHash(@Value("${crypto.pan-hash-pepper}") String pepper) {
        if (pepper == null || pepper.isBlank()) throw new IllegalArgumentException("PAN_HASH_PEPPER não definido");
        return new PanHash(pepper);
    }
}
