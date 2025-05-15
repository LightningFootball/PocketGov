package com.pocketgov.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Utility for converting between JSON and Java objects
 *
 * @author Zerun Li @u8014096
 */
public class JsonUtil {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static Object fromJson(InputStream stream) throws Exception {
        return mapper.readValue(stream, Object.class);
    }

    public static InputStream toJsonStream(Object data) throws Exception {
        byte[] b = mapper.writeValueAsBytes(data);
        return new ByteArrayInputStream(b);
    }
}