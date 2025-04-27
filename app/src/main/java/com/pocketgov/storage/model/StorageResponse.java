package com.pocketgov.storage.model;

import java.util.UUID;

/**
 * Encapsulation class for storage responses
 *
 * @author Zerun Li
 */
public class StorageResponse<T> {
    private final boolean success;
    private final String message;
    private final T data;
    private final OperationType operationType;
    private final UUID uuid;

    private StorageResponse(Builder<T> builder) {
        this.success = builder.success;
        this.message = builder.message;
        this.data = builder.data;
        this.operationType = builder.operationType;
        this.uuid = builder.uuid;
    }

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

    // Entry point for read response builder
    public static <T> ReadResponseBuilder<T> forRead(boolean success, String message, T data,
                                                     OperationType operationType, UUID uuid) {
        return new ReadResponseBuilder<>(success, message, data, operationType, uuid);
    }

    // Entry point for write response builder
    public static <T> WriteResponseBuilder<T> forWrite(boolean success, String message,
                                                       OperationType operationType, UUID uuid) {
        return new WriteResponseBuilder<>(success, message, operationType, uuid);
    }

    // Entry point for delete response builder
    public static <T> DeleteResponseBuilder<T> forDelete(boolean success, String message,
                                                         OperationType operationType, UUID uuid) {
        return new DeleteResponseBuilder<>(success, message, operationType, uuid);
    }

    // Response builder for read operations
    public static class ReadResponseBuilder<T> {
        private final boolean success;
        private final String message;
        private final T data;
        private final OperationType operationType;
        private final UUID uuid;

        private ReadResponseBuilder(boolean success, String message, T data,
                                    OperationType operationType, UUID uuid) {
            this.success = success;
            if (message == null) {
                throw new IllegalArgumentException("message cannot be null");
            }
            this.message = message;

            // 对于读取操作，成功时data不能为空，失败时data必须为空
            if (success && data == null) {
                throw new IllegalArgumentException("data cannot be null for successful read operation");
            }
            if (!success && data != null) {
                throw new IllegalArgumentException("data must be null for failed read operation");
            }
            this.data = data;

            if (operationType == null) {
                throw new IllegalArgumentException("operationType cannot be null");
            }
            if (operationType != OperationType.READ) {
                throw new IllegalArgumentException("operationType must be READ for read response");
            }
            this.operationType = operationType;

            if (uuid == null) {
                throw new IllegalArgumentException("uuid cannot be null");
            }
            this.uuid = uuid;
        }

        public StorageResponse<T> build() {
            Builder<T> builder = new Builder<>();
            builder.success = this.success;
            builder.message = this.message;
            builder.data = this.data;
            builder.operationType = this.operationType;
            builder.uuid = this.uuid;
            return new StorageResponse<>(builder);
        }
    }

    // Response builder for write operations
    public static class WriteResponseBuilder<T> {
        private final boolean success;
        private final String message;
        private T data = null;
        private final OperationType operationType;
        private final UUID uuid;

        private WriteResponseBuilder(boolean success, String message,
                                     OperationType operationType, UUID uuid) {
            this.success = success;
            if (message == null) {
                throw new IllegalArgumentException("message cannot be null");
            }
            this.message = message;
            if (operationType == null) {
                throw new IllegalArgumentException("operationType cannot be null");
            }
            if (operationType != OperationType.WRITE) {
                throw new IllegalArgumentException("operationType must be WRITE for write response");
            }
            this.operationType = operationType;

            if (uuid == null) {
                throw new IllegalArgumentException("uuid cannot be null");
            }
            this.uuid = uuid;
        }

        public WriteResponseBuilder<T> data(T data) {
            this.data = data;
            return this;
        }

        public StorageResponse<T> build() {
            Builder<T> builder = new Builder<>();
            builder.success = this.success;
            builder.message = this.message;
            builder.data = this.data;
            builder.operationType = this.operationType;
            builder.uuid = this.uuid;
            return new StorageResponse<>(builder);
        }
    }

    // Response builder for delete operations
    public static class DeleteResponseBuilder<T> {
        private final boolean success;
        private final String message;
        private T data = null;
        private final OperationType operationType;
        private final UUID uuid;

        private DeleteResponseBuilder(boolean success, String message,
                                      OperationType operationType, UUID uuid) {
            this.success = success;
            if (message == null) {
                throw new IllegalArgumentException("message cannot be null");
            }
            this.message = message;
            if (operationType == null) {
                throw new IllegalArgumentException("operationType cannot be null");
            }
            if (operationType != OperationType.DELETE) {
                throw new IllegalArgumentException("operationType must be DELETE for delete response");
            }
            this.operationType = operationType;

            if (uuid == null) {
                throw new IllegalArgumentException("uuid cannot be null");
            }
            this.uuid = uuid;
        }

        public DeleteResponseBuilder<T> data(T data) {
            this.data = data;
            return this;
        }

        public StorageResponse<T> build() {
            Builder<T> builder = new Builder<>();
            builder.success = this.success;
            builder.message = this.message;
            builder.data = this.data;
            builder.operationType = this.operationType;
            builder.uuid = this.uuid;
            return new StorageResponse<>(builder);
        }
    }

    // Generic private builder
    private static class Builder<T> {
        private boolean success;
        private String message;
        private T data;
        private OperationType operationType;
        private UUID uuid;
    }
}