// FileStorageConfig.java 的修改
package com.pocketgov.repository.datastructured.file;

import android.content.Context;

import com.pocketgov.repository.objectstorage.local.LocalStorageConfig;

import java.io.File;
import java.util.UUID;

/**
 * File Storage Configuration
 * Provides configuration and path management for structured data file storage
 *
 * @author Zerun Li @u8014096
 */
public class FileStorageConfig {
    private static Context applicationContext;
    private static File dataDirectory;

    // Directory name constants
    private static final String STRUCTURED_DATA_DIR = "structured_data";

    /**
     * Initialize the configuration
     * 
     * @param context Application context
     */
    public static void initialize(Context context) {
        applicationContext = context.getApplicationContext();

        // Ensure LocalStorageConfig is initialized
        try {
            LocalStorageConfig.getBaseDirectory();
        } catch (IllegalStateException e) {
            LocalStorageConfig.initialize(applicationContext);
        }

        // Create structured data directory under application file directory
        dataDirectory = new File(LocalStorageConfig.getBaseDirectory(), STRUCTURED_DATA_DIR);
        if (!dataDirectory.exists()) {
            dataDirectory.mkdirs();
        }
    }

    /**
     * Get the application context
     * 
     * @return Application context
     */
    public static Context getContext() {
        validateInitialization();
        return applicationContext;
    }

    /**
     * Get the root directory for structured data storage
     * 
     * @return Storage directory
     */
    public static File getDataDirectory() {
        validateInitialization();
        return dataDirectory;
    }

    /**
     * Get file path based on UUID
     * 
     * @param fileId File UUID
     * @return Corresponding file path
     */
    public static File getFileForId(UUID fileId) {
        validateInitialization();
        return new File(dataDirectory, fileId.toString() + ".json");
    }

    /**
     * Verify if configuration is initialized
     * Throws IllegalStateException if not initialized
     */
    private static void validateInitialization() {
        if (applicationContext == null) {
            throw new IllegalStateException("FileStorageConfig not initialized. Please call initialize(Context) method first");
        }
    }
}