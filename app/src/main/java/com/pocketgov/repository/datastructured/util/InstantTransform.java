package com.pocketgov.repository.datastructured.util;

import org.simpleframework.xml.transform.Transform;

import java.time.Instant;

/**
 * XML Transformer for Instant class
 * Supports conversion between Instant objects and strings
 * Note: Must be a public class to be accessible by SimpleXML
 *
 * @author Zerun Li @u8014096
 */
public class InstantTransform implements Transform<Instant> {
    /**
     * Convert string to Instant object
     *
     * @param value String representation of an Instant
     * @return Instant object
     * @throws Exception If parsing fails
     */
    @Override
    public Instant read(String value) throws Exception {
        return Instant.parse(value);
    }

    /**
     * Convert Instant object to string
     *
     * @param instant Instant object to convert
     * @return String representation of the Instant
     * @throws Exception If conversion fails
     */
    @Override
    public String write(Instant instant) throws Exception {
        return instant.toString();
    }
}
