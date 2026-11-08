package com.urbantech.smartcity360.decorator;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPOutputStream;

/** Concrete Decorator: GZIP compression (Base64 encoded so it stays text). */
public class CompressionDecorator extends StreamDecorator {
    public CompressionDecorator(DataStream wrapped) { super(wrapped); }

    @Override
    protected String apply(String input) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(input.getBytes(StandardCharsets.UTF_8));
            gz.finish();
            return "GZ[" + Base64.getEncoder().encodeToString(bos.toByteArray()) + "]";
        } catch (Exception e) {
            throw new IllegalStateException("Compression failed", e);
        }
    }

    @Override
    public String layerName() { return "Compression"; }
}
