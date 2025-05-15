package com.pocketgov.repository.datastructured.util;

import org.simpleframework.xml.transform.Transform;

import java.util.UUID;

/**
 * XML Transformer for UUID class
 * Supports conversion between UUID objects and strings
 * Note: Must be a public class to be accessible by SimpleXML
 *
 * @author Zerun Li @u8014096
 */
public class UUIDTransform implements Transform<UUID> {
    /**
     * Convert string to UUID object
     *
     * @param value String representation of a UUID
     * @return UUID object
     * @throws Exception If parsing fails
     */
    @Override
    public UUID read(String value) throws Exception {
        return UUID.fromString(value);
    }

    /**
     * Convert UUID object to string
     *
     * @param uuid UUID object to convert
     * @return String representation of the UUID
     * @throws Exception If conversion fails
     */
    @Override
    public String write(UUID uuid) throws Exception {
        return uuid.toString();
    }
}
