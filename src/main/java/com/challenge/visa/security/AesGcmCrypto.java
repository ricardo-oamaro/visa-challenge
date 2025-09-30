package com.challenge.visa.security;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class AesGcmCrypto {
    private static final int GCM_TAG_BITS = 128;
    private static final int IV_LEN = 12;
    private final byte version;
    private final byte[] key;
    private final SecureRandom rnd = new SecureRandom();


    public AesGcmCrypto(byte version, byte[] key) {
        this.version = version;
        this.key = key;
    }

    public String encrypt(String plaintext) {
        if (plaintext == null) return null;
        try {
            byte[] iv = new byte[IV_LEN];
            rnd.nextBytes(iv);
            var cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] ct = cipher.doFinal(plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            byte[] out = new byte[1 + IV_LEN + ct.length]; // version|iv|ct(tag embutida)
            out[0] = version;
            System.arraycopy(iv, 0, out, 1, IV_LEN);
            System.arraycopy(ct, 0, out, 1 + IV_LEN, ct.length);
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) { throw new IllegalStateException("Encrypt failed", e); }
    }

    public String decrypt(String b64) {
        if (b64 == null) return null;
        try {
            byte[] data = Base64.getDecoder().decode(b64);
            byte v = data[0]; // pode validar versão aqui
            byte[] iv = java.util.Arrays.copyOfRange(data, 1, 1 + IV_LEN);
            byte[] ct = java.util.Arrays.copyOfRange(data, 1 + IV_LEN, data.length);

            var cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] pt = cipher.doFinal(ct);
            return new String(pt, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) { throw new IllegalStateException("Decrypt failed", e); }
    }
}
