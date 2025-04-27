package com.pocketgov.storage.config;

import java.io.IOException;
import java.util.Properties;

/**
 * This class is used to read the configuration for the storage system.
 *
 * @author Zerun Li
 */
public class StorageConfig {
    private static final String CONFIG_FILE = "storage.properties";
    // The storage mode for structured data. Database or JSON/XML.
    private static String structuredMode;
    // The storage mode for unstructured data. Object storage or internal file system.
    private static String unstructuredMode;

    static {
        try {
            Properties props = new Properties();
            props.load(StorageConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE));
            structuredMode = props.getProperty("storage.structuredMode");
            unstructuredMode = props.getProperty("storage.unstructuredMode");
        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to load Storage config: " + CONFIG_FILE, e);
        }
    }

    public static String getStructuredMode() {
        return structuredMode;
    }
    public static String getUnstructuredMode() {
        return unstructuredMode;
    }
}
