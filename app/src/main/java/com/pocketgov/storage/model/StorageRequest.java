package com.pocketgov.storage.model;

import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;

import java.util.Map;
import java.util.UUID;

/**
 * Encapsulates storage request details for both structured and unstructured data operations.
 * This class provides a builder pattern implementation for creating properly validated
 * storage requests with appropriate parameters based on operation type and storage type.
 *
 * The StorageRequest supports:
 * - READ, WRITE, DELETE operations
 * - STRUCTURED and UNSTRUCTURED storage types
 * - Appropriate validation for each operation/storage type combination
 *
 * @author Zerun Li
 * @param <T> The type of data being stored or retrieved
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

    /**
     * Private constructor used by the Builder to create a StorageRequest instance.
     *
     * @param builder The builder containing the configuration for this request
     */
    private StorageRequest(Builder<T> builder) {
        this.operationType = builder.operationType;
        this.storageType = builder.storageType;
        this.uuid = builder.uuid;
        this.data = builder.data;
        this.fileInfo = builder.fileInfo;
    }

    /**
     * Gets the operation type for this storage request.
     *
     * @return The operation type (READ, WRITE, DELETE, or UNKNOWN)
     */
    public OperationType getOperationType() {
        return operationType;
    }

    /**
     * Gets the storage type for this request.
     *
     * @return The storage type (STRUCTURED or UNSTRUCTURED)
     */
    public StorageType getStorageType() {
        return storageType;
    }

    /**
     * Gets the UUID identifying the resource being operated on.
     *
     * @return The UUID of the resource
     */
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Gets the data associated with this request, typically used for WRITE operations.
     *
     * @return The data payload, or null if not applicable
     */
    public T getData() {
        return data;
    }

    /**
     * Gets the file metadata associated with this request, only used for UNSTRUCTURED WRITE operations.
     *
     * @return The ObjectFileInfo containing metadata about the file, or null if not applicable
     */
    public ObjectFileInfo getFileInfo() {
        return fileInfo;
    }


    /**
     * Builder class for creating properly configured StorageRequest instances with validation.
     *
     * @param <T> The type of data being stored or retrieved
     */
    public static class Builder<T> {
        private OperationType operationType;
        private StorageType storageType;
        private UUID uuid;
        private T data;
        private ObjectFileInfo fileInfo;

        /**
         * Sets the operation type for this request.
         *
         * @param operationType The operation type (READ, WRITE, DELETE)
         * @return This builder instance for method chaining
         */
        public Builder<T> operationType(OperationType operationType) {
            this.operationType = operationType;
            return this;
        }

        /**
         * Sets the storage type for this request.
         *
         * @param storageType The storage type (STRUCTURED or UNSTRUCTURED)
         * @return This builder instance for method chaining
         */
        public Builder<T> storageType(StorageType storageType) {
            this.storageType = storageType;
            return this;
        }

        /**
         * Sets the UUID identifying the resource being operated on.
         *
         * @param uuid The UUID of the resource
         * @return This builder instance for method chaining
         */
        public Builder<T> uuid(UUID uuid) {
            this.uuid = uuid;
            return this;
        }

        /**
         * Sets the data payload for this request, required for WRITE operations.
         * For STRUCTURED storage, data must be a DataRecord.
         * For UNSTRUCTURED storage, data must be an InputStream.
         *
         * @param data The data to be written
         * @return This builder instance for method chaining
         */
        public Builder<T> data(T data) {
            this.data = data;
            return this;
        }

        /**
         * Sets the file metadata for this request, required for UNSTRUCTURED WRITE operations.
         * Contains information such as filename, content type, and other metadata.
         *
         * @param fileInfo The ObjectFileInfo containing file metadata
         * @return This builder instance for method chaining
         */
        public Builder<T> fileInfo(ObjectFileInfo fileInfo) {
            this.fileInfo = fileInfo;
            return this;
        }

        /**
         * Builds and validates a StorageRequest instance based on the current builder state.
         * Performs comprehensive validation to ensure the request is properly configured:
         * - Validates required fields are present
         * - Ensures data is only provided for WRITE operations
         * - Ensures fileInfo is only provided for UNSTRUCTURED WRITE operations
         * - Validates data types match the storage type
         * - For UNSTRUCTURED WRITE, validates UUID consistency between request and fileInfo
         *
         * @return A properly configured and validated StorageRequest instance
         * @throws IllegalStateException If required fields are missing
         * @throws IllegalArgumentException If validation fails for various reasons
         */
        public StorageRequest<T> build() {
            // 1. Validate required fields: OperationType, StorageType, UUID
            if (operationType == null || storageType == null || uuid == null) {
                throw new IllegalStateException("OperationType, StorageType, and UUID must be set.");
            }

            // 2. Verify that data is only provided for WRITE operations
            if (operationType != OperationType.WRITE && data != null) {
                throw new IllegalArgumentException("Data can only be provided for WRITE operations.");
            }

            // 3. Verify that fileInfo is only provided for UNSTRUCTURED WRITE operations
            if ((operationType != OperationType.WRITE || storageType != StorageType.UNSTRUCTURED)
                    && fileInfo != null) {
                throw new IllegalArgumentException("FileInfo can only be provided for UNSTRUCTURED WRITE operations.");
            }

            // Write-specific validations
            if (operationType == OperationType.WRITE) {
                // For unstructured writes, validate fileInfo and data type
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

                // For structured writes, validate data type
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