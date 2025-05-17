package pocketgov.repository.objectstorage.local;

import java.io.File;

/**
 * LocalStorageConfig class for the test environment
 * Used in the test environment, different from the production LocalStorageConfig
 *
 * @author Zerun Li
 */
public class LocalStorageConfig {
    private static File baseDirectory;
    private static File cacheDirectory;

    public void setRootDirectory(String rootPath) {
        baseDirectory = new File(rootPath);
        cacheDirectory = new File(rootPath, "cache");
        if (!cacheDirectory.exists()) {
            cacheDirectory.mkdirs();
        }
    }

    public static File getBaseDirectory() {
        validateInitialization();
        return baseDirectory;
    }

    public static File getCacheDirectory() {
        validateInitialization();
        return cacheDirectory;
    }

    // Get the storage directory for a specific file type
    public static File getDirectoryForType(String type) {
        File typeDir = new File(baseDirectory, type);
        if (!typeDir.exists()) {
            typeDir.mkdirs();
        }
        return typeDir;
    }

    private static void validateInitialization() {
        if (baseDirectory == null) {
            throw new IllegalStateException("LocalStorageConfig is not initialized. Please call setRootDirectory method first.");
        }
    }
} 