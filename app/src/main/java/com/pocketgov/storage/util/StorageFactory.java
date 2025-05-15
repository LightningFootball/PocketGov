package com.pocketgov.storage.util;

import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import com.pocketgov.repository.datastructured.file.FileDataStorageRepository;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;
import com.pocketgov.repository.objectstorage.minio.MinioStorageRepository;
import com.pocketgov.storage.config.StorageConfig;

/**
 * Factory class for creating appropriate storage repository instances based on the application's configuration.
 * <p>
 * This factory abstracts the details of repository creation, allowing the application to obtain properly
 * configured repository instances without needing to know implementation details. It uses the storage
 * configurations defined in {@link StorageConfig} to determine which implementation to provide.
 * <p>
 * The factory supports different storage implementations for both structured data (e.g., file-based
 * or database-based) and unstructured data (e.g., local file system or MinIO object storage).
 *
 * @author Zerun Li @u8014096
 * @see StorageConfig For the configuration of storage modes
 * @see DataStorageRepository For structured data storage
 * @see ObjectStorageRepository For unstructured object storage
 */
public class StorageFactory {

    // Prevent instantiation
    private StorageFactory() {
    }

    /**
     * Gets a DataStorageRepository instance based on the current configuration.
     * <p>
     * This method reads the structured storage mode from the configuration and
     * returns the appropriate implementation of DataStorageRepository.
     *
     * @return An instance of DataStorageRepository configured according to application settings
     * @throws IllegalArgumentException If the configured structured storage mode is invalid
     */
    public static DataStorageRepository getDataStorageRepository() {
        String mode = StorageConfig.getStructuredMode();
        switch (mode.toLowerCase()) {
            case "file":
                return new FileDataStorageRepository();
            // case "database":
            //     // return new DatabaseStorageRepository();
            default:
                throw new IllegalArgumentException("Unknown structured storage mode: " + mode);
        }
    }

    /**
     * Gets an ObjectStorageRepository instance based on the current configuration.
     * <p>
     * This method reads the unstructured storage mode from the configuration and
     * returns the appropriate implementation of ObjectStorageRepository.
     *
     * @return An instance of ObjectStorageRepository configured according to application settings
     * @throws IllegalArgumentException If the configured unstructured storage mode is invalid
     */
    public static ObjectStorageRepository getObjectStorageRepository() {
        String mode = StorageConfig.getUnstructuredMode();
        switch (mode.toLowerCase()) {
            case "local":
                return new LocalStorageRepository();
            case "minio":
                return new MinioStorageRepository();
            default:
                throw new IllegalArgumentException("Unknown object storage mode: " + mode);
        }
    }
}