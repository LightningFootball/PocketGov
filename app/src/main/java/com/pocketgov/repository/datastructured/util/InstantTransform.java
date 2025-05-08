package com.pocketgov.repository.datastructured.util;

import org.simpleframework.xml.transform.Transform;

import java.time.Instant;

/**
 * Instant的XML转换器，支持Instant和字符串之间的转换
 * 注意：必须是public类，才能被SimpleXML访问
 */
public class InstantTransform implements Transform<Instant> {
    @Override
    public Instant read(String value) throws Exception {
        return Instant.parse(value);
    }

    @Override
    public String write(Instant instant) throws Exception {
        return instant.toString();
    }
}
