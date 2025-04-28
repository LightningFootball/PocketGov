package com.pocketgov.storage.model;

import com.pocketgov.repository.objectstorage.common.ObjectFileInfo; // 新增导入

import java.util.Map;
import java.util.UUID;

/**
 * This class is used to encapsulate storage requests.
 *
 * @author Zerun Li
 */
public class StorageRequest<T> {
    // OperationType: READ, WRITE, DELETE, UNKNOWN
    private final OperationType operationType;
    // StorageType: STRUCTURED, UNSTRUCTURED
    private final StorageType storageType;
    private final UUID uuid;
    // Only for WRITE
    private final T data;
    // Only for UNSTRUCTURED WRITE
    private final ObjectFileInfo fileInfo;

    private StorageRequest(Builder<T> builder) {
        this.operationType = builder.operationType;
        this.storageType = builder.storageType;
        this.uuid = builder.uuid;
        this.data = builder.data;
        this.fileInfo = builder.fileInfo;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public StorageType getStorageType() {
        return storageType;
    }

    public UUID getUuid() {
        return uuid;
    }

    public T getData() {
        return data;
    }

    public ObjectFileInfo getFileInfo() { // 新增 Getter
        return fileInfo;
    }


    // Builder class
    public static class Builder<T> {
        private OperationType operationType;
        private StorageType storageType;
        private UUID uuid;
        private T data;
        private ObjectFileInfo fileInfo;

        public Builder<T> operationType(OperationType operationType) {
            this.operationType = operationType;
            return this;
        }

        public Builder<T> storageType(StorageType storageType) {
            this.storageType = storageType;
            return this;
        }

        public Builder<T> uuid(UUID uuid) {
            this.uuid = uuid;
            return this;
        }

        public Builder<T> data(T data) {
            this.data = data;
            return this;
        }

        public Builder<T> fileInfo(ObjectFileInfo fileInfo) {
            this.fileInfo = fileInfo;
            return this;
        }

        public StorageRequest<T> build() {
            // 1. 验证必选项：OperationType, StorageType, UUID
            if (operationType == null || storageType == null || uuid == null) {
                throw new IllegalStateException("OperationType, StorageType, and UUID must be set.");
            }
            
            // 2. 验证 data 只在写入时可用
            if (operationType != OperationType.WRITE && data != null) {
                throw new IllegalArgumentException("Data can only be provided for WRITE operations.");
            }
            
            // 3. 验证 fileInfo 只在非结构化写入时可用
            if ((operationType != OperationType.WRITE || storageType != StorageType.UNSTRUCTURED) 
                && fileInfo != null) {
                throw new IllegalArgumentException("FileInfo can only be provided for UNSTRUCTURED WRITE operations.");
            }
            
            // 写入特定验证
            if (operationType == OperationType.WRITE) {
                // 对于非结构化写入，验证 fileInfo 和 data 类型
                if (storageType == StorageType.UNSTRUCTURED) {
                    if (data == null || !(data instanceof java.io.InputStream)) {
                        throw new IllegalArgumentException("For UNSTRUCTURED WRITE, data must be an InputStream.");
                    }
                    if (fileInfo == null) {
                        throw new IllegalArgumentException("For UNSTRUCTURED WRITE, fileInfo must be provided.");
                    }
                    if (!uuid.equals(fileInfo.getId())) {
                        throw new IllegalArgumentException("UUID in request must match UUID in fileInfo for UNSTRUCTURED WRITE.");
                    }
                }
                
                // 对于结构化写入，验证 data 类型
                if (storageType == StorageType.STRUCTURED) {
                    if (data == null || !(data instanceof com.pocketgov.repository.datastructured.common.DataRecord)) {
                        throw new IllegalArgumentException("For STRUCTURED WRITE, data must be a DataRecord.");
                    }
                }
            }

            return new StorageRequest<>(this);
        }
    }
}
