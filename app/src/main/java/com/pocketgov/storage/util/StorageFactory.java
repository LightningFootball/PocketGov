package com.pocketgov.storage.util;

import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import com.pocketgov.repository.datastructured.file.FileDataStorageRepository;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;
import com.pocketgov.repository.objectstorage.minio.MinioStorageRepository;
import com.pocketgov.storage.config.StorageConfig;

/**
 * The StorageFactory class is responsible for creating instances of storage implementations
 * based on the provided configuration.
 *
 * @author Zerun Li
 */
public class StorageFactory {

    // 防止实例化
    private StorageFactory() {}

    /**
     * 根据配置获取 DataStorageRepository 实例。
     *
     * @return DataStorageRepository 的实例。
     * @throws IllegalArgumentException 如果配置的模式无效。
     */
    public static DataStorageRepository getDataStorageRepository() {
        String mode = StorageConfig.getStructuredMode();
        switch (mode.toLowerCase()) {
            case "file":
                return new FileDataStorageRepository();
            // case "database":
            //     // return new DatabaseStorageRepository();
            default:
                throw new IllegalArgumentException("未知的结构化存储模式: " + mode);
        }
    }

    /**
     * 根据配置获取 ObjectStorageRepository 实例。
     *
     * @return ObjectStorageRepository 的实例。
     * @throws IllegalArgumentException 如果配置的模式无效。
     */
    public static ObjectStorageRepository getObjectStorageRepository() {
        String mode = StorageConfig.getUnstructuredMode();
        switch (mode.toLowerCase()) {
            case "local":
                return new LocalStorageRepository();
            case "minio":
                return new MinioStorageRepository();
            default:
                throw new IllegalArgumentException("未知的对象存储模式: " + mode);
        }
    }
}
