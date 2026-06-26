package com.dv16888.www.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPInputStream;

/**
 * Makes chat payloads readable in {@code chat-message*.log} files.
 * Client payloads are often base64-encoded gzip (magic in base64 starts with {@code H4sI}).
 */
public final class ChatLogContent {

    private ChatLogContent() {
    }

    /**
     * If {@code content} is base64+gzip UTF-8 text, returns the decompressed string;
     * otherwise returns {@code content} unchanged. Skips work for {@code image} type.
     */
    public static String toReadableForLog(String type, String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        if ("image".equals(type)) {
            return content;
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(content);
            if (decoded.length < 2 || decoded[0] != (byte) 0x1f || decoded[1] != (byte) 0x8b) {
                return content;
            }
            try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(decoded));
                 ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = gis.read(buf)) >= 0) {
                    bos.write(buf, 0, n);
                }
                return bos.toString(StandardCharsets.UTF_8.name());
            }
        } catch (Exception e) {
            return content;
        }
    }
}
