package com.pocketgov.util;

import java.util.UUID;

/**
 * Utility class for generating unique identifiers
 *
 * @author Zerun Li @u8014096
 */
public class IdGenerator {

    /**
     * Generates a random UUID
     *
     * @return a new random UUID
     */
    public static UUID generateUuid() {
        return UUID.randomUUID();
    }

    /**
     * Generates a name-based UUID using the specified name
     *
     * @param name the name to use for UUID generation
     * @return a name-based UUID
     */
    public static UUID generateNameBasedUuid(String name) {
        return UUID.nameUUIDFromBytes(name.getBytes());
    }

    // 私有构造函数防止实例化
    private IdGenerator() {
        throw new AssertionError("Utility class should not be instantiated");
    }
}