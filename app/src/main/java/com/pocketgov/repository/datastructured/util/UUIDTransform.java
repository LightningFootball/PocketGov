package com.pocketgov.repository.datastructured.util;

import org.simpleframework.xml.transform.Transform;

import java.util.UUID;

/**
 * UUID的XML转换器，支持UUID和字符串之间的转换
 * 注意：必须是public类，才能被SimpleXML访问
 */
public class UUIDTransform implements Transform<UUID> {
    @Override
    public UUID read(String value) throws Exception {
        return UUID.fromString(value);
    }

    @Override
    public String write(UUID uuid) throws Exception {
        return uuid.toString();
    }
}
