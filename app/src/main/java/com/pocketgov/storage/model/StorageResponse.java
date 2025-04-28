package com.pocketgov.storage.model;

import com.pocketgov.repository.objectstorage.common.ObjectFileInfo; // 新增导入

import java.util.UUID;

/**
 * Encapsulation class for storage responses
 *
 * @author Zerun Li
 */
/**
 * Represents the response of a storage operation.
 *
 * @param <T> The type of data returned (e.g., InputStream for unstructured read, DataRecord for structured read).
 */
public class StorageResponse<T> {
    private final boolean success;
    private final String message;
    private final OperationType operationType;
    private final UUID uuid;
    // for READ only
    private final T data;
    // for UNSTRUCTURED READ only
    private final ObjectFileInfo fileInfo;

    // Private constructor, use static factory methods or builder
    private StorageResponse(boolean success, String message, T data, OperationType operationType, UUID uuid, ObjectFileInfo fileInfo) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.operationType = operationType;
        this.uuid = uuid;
        this.fileInfo = fileInfo;
    }

    // Getters
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public UUID getUuid() {
        return uuid;
    }

    public ObjectFileInfo getFileInfo() { // 新增 Getter
        return fileInfo;
    }

    // --- Builder Pattern ---

    public static class Builder<T> {
        private boolean success;
        private String message;
        private OperationType operationType;
        private UUID uuid;
        // for READ only
        private T data;
        // for UNSTRUCTURED READ only
        private ObjectFileInfo fileInfo;

        // Private constructor for builder
        private Builder() {}

        public Builder<T> success(boolean success) {
            this.success = success;
            return this;
        }

        public Builder<T> message(String message) {
            this.message = message;
            return this;
        }

        public Builder<T> data(T data) {
            this.data = data;
            return this;
        }

        public Builder<T> operationType(OperationType operationType) {
            this.operationType = operationType;
            return this;
        }

        public Builder<T> uuid(UUID uuid) {
            this.uuid = uuid;
            return this;
        }

        public Builder<T> fileInfo(ObjectFileInfo fileInfo) {
            this.fileInfo = fileInfo;
            return this;
        }

        public StorageResponse<T> build() {
            // 1. 验证必选项：success, message, OperationType, UUID
            if (operationType == null) {
                throw new IllegalStateException("OperationType must be set for StorageResponse.");
            }
            if (message == null) {
                throw new IllegalStateException("Message must be set for StorageResponse.");
            }
            if (uuid == null) {
                throw new IllegalStateException("UUID must be set for StorageResponse.");
            }

            // 2. 验证 data 只在读取操作时可用
            if (operationType != OperationType.READ && data != null) {
                throw new IllegalArgumentException("Data can only be provided for READ operations.");
            }

            // 3. 验证 fileInfo 只在非结构化读取时可用（数据是InputStream表示非结构化读取）
            if (fileInfo != null) {
                if (operationType != OperationType.READ || !(data instanceof java.io.InputStream)) {
                    throw new IllegalArgumentException("FileInfo can only be provided for unstructured READ operations.");
                }
            }

            // 4. 如果是成功的读取操作，验证 data 不为空
            if (operationType == OperationType.READ && success && data == null) {
                throw new IllegalArgumentException("Data cannot be null for successful READ operations.");
            }

            return new StorageResponse<>(success, message, data, operationType, uuid, fileInfo);
        }

    }

    // Static factory methods to start building specific response types

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    // Convenience static methods (optional, can use builder directly)
    public static <T> StorageResponse<T> successRead(String message, T data, UUID uuid, ObjectFileInfo fileInfo) {
        return StorageResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .operationType(OperationType.READ)
                .uuid(uuid)
                .fileInfo(fileInfo)
                .build();
    }

     public static <T> StorageResponse<T> successWrite(String message, UUID uuid, ObjectFileInfo fileInfo) {
         return StorageResponse.<T>builder()
                 .success(true)
                 .message(message)
                 .data(null)
                 .operationType(OperationType.WRITE)
                 .uuid(uuid)
                 .fileInfo(fileInfo) // 返回保存/更新后的 fileInfo
                 .build();
     }

     public static <T> StorageResponse<T> successDelete(String message, UUID uuid) {
         return StorageResponse.<T>builder()
                 .success(true)
                 .message(message)
                 .data(null)
                 .operationType(OperationType.DELETE)
                 .uuid(uuid)
                 .fileInfo(null)
                 .build();
     }

     public static <T> StorageResponse<T> failure(String message, OperationType operationType, UUID uuid) {
         return StorageResponse.<T>builder()
                 .success(false)
                 .message(message)
                 .data(null)
                 .operationType(operationType)
                 .uuid(uuid)
                 .fileInfo(null)
                 .build();
     }
}
