package com.urbantech.smartcity360.decorator;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/** Concrete Decorator: AES-256-GCM encryption. Demo key only; use a key store in production. */
public class EncryptionDecorator extends StreamDecorator {
    private static final byte[] KEY = "SmartCity360-Demo-Key-32-Bytes!!".getBytes(StandardCharsets.UTF_8);
    private static final SecureRandom RANDOM = new SecureRandom();

    public EncryptionDecorator(DataStream wrapped) { super(wrapped); }

    @Override
    protected String apply(String input) {
        try {
            byte[] iv = new byte[12];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY, "AES"), new GCMParameterSpec(128, iv));
            byte[] enc = cipher.doFinal(input.getBytes(StandardCharsets.UTF_8));
            ByteBuffer out = ByteBuffer.allocate(iv.length + enc.length).put(iv).put(enc);
            return "ENC[" + Base64.getEncoder().encodeToString(out.array()) + "]";
        } catch (Exception e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    @Override
    public String layerName() { return "Encryption"; }
}
