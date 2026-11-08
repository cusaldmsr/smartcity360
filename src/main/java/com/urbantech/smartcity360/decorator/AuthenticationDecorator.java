package com.urbantech.smartcity360.decorator;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Concrete Decorator: appends an HMAC-SHA256 signature so the receiver can verify the sender. */
public class AuthenticationDecorator extends StreamDecorator {
    private static final byte[] SECRET = "SmartCity360-HMAC-Secret".getBytes(StandardCharsets.UTF_8);

    public AuthenticationDecorator(DataStream wrapped) { super(wrapped); }

    @Override
    protected String apply(String input) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET, "HmacSHA256"));
            String sig = Base64.getEncoder().encodeToString(mac.doFinal(input.getBytes(StandardCharsets.UTF_8)));
            return input + "|SIG[" + sig + "]";
        } catch (Exception e) {
            throw new IllegalStateException("Signing failed", e);
        }
    }

    @Override
    public String layerName() { return "Authentication"; }
}
