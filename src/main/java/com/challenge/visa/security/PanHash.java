package com.challenge.visa.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class PanHash {
    private final String pepper;
    public PanHash(@Value("${crypto.pan-hash-pepper}") String pepper) { this.pepper = pepper; }
    public String hash(String pan) {
        try {
            var md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest((pepper + pan).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(out);
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
