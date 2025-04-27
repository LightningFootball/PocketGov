package com.pocketgov.storage.model;

import java.util.Map;
import java.util.UUID;

/**
 * use case:
 * // 读取请求
 * StorageRequest<String> readRequest = StorageRequest.<String>read(
 *     StorageType.SRUCTURED,
 *     UUID.randomUUID()
 * ).build();
 *
 * // 写入请求
 * StorageRequest<String> writeRequest = StorageRequest.<String>write(
 *     StorageType.SRUCTURED,
 *     UUID.randomUUID(),
 *     "数据内容"
 * ).metadata(Map.of("contentType", "text/plain"))
 * .build();
 *
 * // 删除请求
 * StorageRequest<String> deleteRequest = StorageRequest.<String>delete(
 *     StorageType.SRUCTURED,
 *     UUID.randomUUID()
 * ).build();
 */

/**
 * This class is used to encapsulate storage requests.
 *
 * @author Zerun Li
 */
public class StorageRequest<T> {
    private final OperationType operationType;
    private final StorageType storageType;
    private final UUID uuid;
    private final T data;
    private final Map<String, String> metadata;

    private StorageRequest(Builder<T> builder) {
        this.operationType = builder.operationType;
        this.storageType = builder.storageType;
        this.uuid = builder.uuid;
        this.data = builder.data;
        this.metadata = builder.metadata;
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

    public Map<String, String> getMetadata() {
        return metadata;
    }

    // 读取请求的构建器入口
    public static <T> ReadBuilder<T> read(StorageType storageType, UUID uuid) {
        return new ReadBuilder<>(storageType, uuid);
    }

    // 写入请求的构建器入口
    public static <T> WriteBuilder<T> write(StorageType storageType, UUID uuid, T data) {
        return new WriteBuilder<>(storageType, uuid, data);
    }

    // 删除请求的构建器入口
    public static <T> DeleteBuilder<T> delete(StorageType storageType, UUID uuid) {
        return new DeleteBuilder<>(storageType, uuid);
    }

    // 读取操作的构建器
    public static class ReadBuilder<T> {
        private final OperationType operationType = OperationType.READ;
        private final StorageType storageType;
        private final UUID uuid;
        private T data = null;
        private Map<String, String> metadata = null;

        private ReadBuilder(StorageType storageType, UUID uuid) {
            if (storageType == null) {
                throw new IllegalArgumentException("storageType cannot be null");
            }
            if (uuid == null) {
                throw new IllegalArgumentException("uuid cannot be null");
            }
            this.storageType = storageType;
            this.uuid = uuid;
        }

        public ReadBuilder<T> metadata(Map<String, String> metadata) {
            this.metadata = metadata;
            return this;
        }

        public StorageRequest<T> build() {
            Builder<T> builder = new Builder<>();
            builder.operationType = this.operationType;
            builder.storageType = this.storageType;
            builder.uuid = this.uuid;
            builder.data = this.data;
            builder.metadata = this.metadata;
            return new StorageRequest<>(builder);
        }
    }

    // 写入操作的构建器
    public static class WriteBuilder<T> {
        private final OperationType operationType = OperationType.WRITE;
        private final StorageType storageType;
        private final UUID uuid;
        private final T data;
        private Map<String, String> metadata = null;

        private WriteBuilder(StorageType storageType, UUID uuid, T data) {
            if (storageType == null) {
                throw new IllegalArgumentException("storageType不能为空");
            }
            if (uuid == null) {
                throw new IllegalArgumentException("uuid不能为空");
            }
            if (data == null) {
                throw new IllegalArgumentException("data不能为空");
            }
            this.storageType = storageType;
            this.uuid = uuid;
            this.data = data;
        }

        public WriteBuilder<T> metadata(Map<String, String> metadata) {
            this.metadata = metadata;
            return this;
        }

        public StorageRequest<T> build() {
            Builder<T> builder = new Builder<>();
            builder.operationType = this.operationType;
            builder.storageType = this.storageType;
            builder.uuid = this.uuid;
            builder.data = this.data;
            builder.metadata = this.metadata;
            return new StorageRequest<>(builder);
        }
    }

    // 删除操作的构建器
    public static class DeleteBuilder<T> {
        private final OperationType operationType = OperationType.DELETE;
        private final StorageType storageType;
        private final UUID uuid;
        private T data = null;
        private Map<String, String> metadata = null;

        private DeleteBuilder(StorageType storageType, UUID uuid) {
            if (storageType == null) {
                throw new IllegalArgumentException("storageType不能为空");
            }
            if (uuid == null) {
                throw new IllegalArgumentException("uuid不能为空");
            }
            this.storageType = storageType;
            this.uuid = uuid;
        }

        public StorageRequest<T> build() {
            Builder<T> builder = new Builder<>();
            builder.operationType = this.operationType;
            builder.storageType = this.storageType;
            builder.uuid = this.uuid;
            builder.data = this.data;
            builder.metadata = this.metadata;
            return new StorageRequest<>(builder);
        }
    }

    // 通用私有构建器
    private static class Builder<T> {
        private OperationType operationType;
        private StorageType storageType;
        private UUID uuid;
        private T data;
        private Map<String, String> metadata;
    }
}