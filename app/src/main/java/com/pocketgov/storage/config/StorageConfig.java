package com.pocketgov.storage.config;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * This class is used to manage the configuration for the storage system.
 * It uses SharedPreferences to store and retrieve configuration values at runtime.
 *
 * @author Zerun Li
 */
public class StorageConfig {
    private static final String PREFS_NAME = "storage_config";
    private static final String KEY_STRUCTURED_MODE = "structuredMode";
    private static final String KEY_UNSTRUCTURED_MODE = "unstructuredMode";

    // 默认值
    // The default storage mode for structured data. e.g., "file", "database"
    private static final String DEFAULT_STRUCTURED_MODE = "file";
    // The default storage mode for unstructured data. e.g., "local", "minio"
    private static final String DEFAULT_UNSTRUCTURED_MODE = "minio";

    private static SharedPreferences prefs;

    /**
     * Initializes the StorageConfig with the application context.
     * This method should be called once during application startup.
     *
     * @param context The application context.
     */
    public static void initialize(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Gets the configured storage mode for structured data.
     *
     * @return The structured storage mode string.
     */
    public static String getStructuredMode() {
        validateInitialization();
        return prefs.getString(KEY_STRUCTURED_MODE, DEFAULT_STRUCTURED_MODE);
    }

    /**
     * Gets the configured storage mode for unstructured data.
     *
     * @return The unstructured storage mode string.
     */
    public static String getUnstructuredMode() {
        validateInitialization();
        return prefs.getString(KEY_UNSTRUCTURED_MODE, DEFAULT_UNSTRUCTURED_MODE);
    }

    /**
     * Updates the storage configuration.
     * This method can be used to change the storage modes at runtime (e.g., from a settings page).
     *
     * @param structuredMode   The new mode for structured data storage.
     * @param unstructuredMode The new mode for unstructured data storage.
     */
    public static void updateConfiguration(String structuredMode, String unstructuredMode) {
        validateInitialization();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_STRUCTURED_MODE, structuredMode);
        editor.putString(KEY_UNSTRUCTURED_MODE, unstructuredMode);
        editor.apply();
    }

    /**
     * Validates that the StorageConfig has been initialized.
     * Throws an IllegalStateException if initialize() has not been called.
     */
    private static void validateInitialization() {
        if (prefs == null) {
            throw new IllegalStateException("StorageConfig 未初始化。请先调用 initialize(Context) 方法");
        }
    }
}
