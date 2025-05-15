package com.pocketgov.repository.objectstorage.local;

import android.content.Context;

import java.io.File;

/**
 * Local storage configuration class, provides path configuration for Android app local storage
 *
 * @author Zerun Li @u8014096
 */
public class LocalStorageConfig {
    private static Context applicationContext;
    private static File baseDirectory;
    private static File cacheDirectory;

    // Initialization method, should be called on application startup
    public static void initialize(Context context) {
        applicationContext = context.getApplicationContext();
        baseDirectory = applicationContext.getFilesDir();
        cacheDirectory = applicationContext.getCacheDir();
    }

    public static File getBaseDirectory() {
        validateInitialization();
        return baseDirectory;
    }

    public static File getCacheDirectory() {
        validateInitialization();
        return cacheDirectory;
    }

    // Get storage directory for a specific file type
    public static File getDirectoryForType(String type) {
        File typeDir = new File(baseDirectory, type);
        if (!typeDir.exists()) {
            typeDir.mkdirs();
        }
        return typeDir;
    }

    private static void validateInitialization() {
        if (applicationContext == null) {
            throw new IllegalStateException("LocalStorageConfig is not initialized. Please call initialize(Context) method first");
        }
    }
}