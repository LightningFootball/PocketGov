package com.pocketgov.storage.model;

import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;

import java.util.UUID;

/**
 * Represents the response of a storage operation.
 * <p>
 * This class encapsulates all details related to the outcome of a storage operation,
 * including success status, message, operation type, associated UUID, and any returned data.
 * It supports different types of storage operations (read, write, delete) and provides
 * type safety through generic parameters.
 *
 * @param <T> The type of data returned (e.g., InputStream for unstructured read,
 *            DataRecord for structured read)
 * @author Zerun Li @u8014096
 * @see StorageRequest The corresponding request class
 * @see com.pocketgov.storage.presenter.StorageContract The service contract interface
 */
public class StorageResponse<T> {
    private final boolean success;
    private final String message;
    // OperationType: READ, WRITE, DELETE, UNKNOWN
    private final OperationType operationType;
    private final UUID uuid;
    // for READ only
    private final T data;
    // for UNSTRUCTURED READ or WRITE
    private final ObjectFileInfo fileInfo;

    /**
     * Private constructor used by the Builder.
     * Direct instantiation is not allowed to ensure data validation.
     *
     * @param success       Whether the operation was successful
     * @param message       A descriptive message about the operation result
     * @param data          The returned data (for READ operations)
     * @param operationType The type of operation that was performed
     * @param uuid          The unique identifier of the resource
     * @param fileInfo      File metadata (for unstructured READ or WRITE operations)
     */
    private StorageResponse(boolean success, String message, T data, OperationType operationType, UUID uuid, ObjectFileInfo fileInfo) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.operationType = operationType;
        this.uuid = uuid;
        this.fileInfo = fileInfo;
    }

    /**
     * Creates a new builder instance for constructing StorageResponse objects.
     *
     * @param <T> The type of data to be included in the response
     * @return A new builder instance
     */
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    /**
     * Convenience factory method for creating successful READ responses without fileInfo.
     *
     * @param <T>     The type of data being read
     * @param message A descriptive message about the operation
     * @param data    The data read from storage
     * @param uuid    The identifier of the resource
     * @return A successful READ response
     */
    public static <T> StorageResponse<T> successRead(String message, T data, UUID uuid) {
        return StorageResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .operationType(OperationType.READ)
                .uuid(uuid)
                .fileInfo(null)
                .build();
    }

    /**
     * Convenience factory method for creating successful READ responses with fileInfo.
     *
     * @param <T>      The type of data being read
     * @param message  A descriptive message about the operation
     * @param data     The data read from storage
     * @param uuid     The identifier of the resource
     * @param fileInfo File metadata (for unstructured data)
     * @return A successful READ response
     */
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

    /**
     * Convenience factory method for creating successful WRITE responses without fileInfo.
     *
     * @param <T>     The type parameter to maintain generic compatibility
     * @param message A descriptive message about the operation
     * @param uuid    The identifier of the resource
     * @return A successful WRITE response
     */
    public static <T> StorageResponse<T> successWrite(String message, UUID uuid) {
        return StorageResponse.<T>builder()
                .success(true)
                .message(message)
                .data(null)
                .operationType(OperationType.WRITE)
                .uuid(uuid)
                .fileInfo(null)
                .build();
    }

    /**
     * Convenience factory method for creating successful WRITE responses with fileInfo.
     *
     * @param <T>      The type parameter to maintain generic compatibility
     * @param message  A descriptive message about the operation
     * @param uuid     The identifier of the resource
     * @param fileInfo Updated file metadata after write (for unstructured data)
     * @return A successful WRITE response
     */
    public static <T> StorageResponse<T> successWrite(String message, UUID uuid, ObjectFileInfo fileInfo) {
        return StorageResponse.<T>builder()
                .success(true)
                .message(message)
                .data(null)
                .operationType(OperationType.WRITE)
                .uuid(uuid)
                .fileInfo(fileInfo)
                .build();
    }

    /**
     * Convenience factory method for creating successful DELETE responses.
     *
     * @param <T>     The type parameter to maintain generic compatibility
     * @param message A descriptive message about the operation
     * @param uuid    The identifier of the deleted resource
     * @return A successful DELETE response
     */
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

    /**
     * Convenience factory method for creating failure responses for any operation type.
     *
     * @param <T>           The type parameter to maintain generic compatibility
     * @param message       A descriptive error message
     * @param operationType The type of operation that failed
     * @param uuid          The identifier of the resource
     * @return A failure response
     */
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

    /**
     * Returns whether the storage operation was successful.
     *
     * @return true if the operation succeeded, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns a descriptive message about the operation result.
     *
     * @return A message describing the operation outcome
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the data from a READ operation. This will be null for WRITE and DELETE operations.
     *
     * @return The retrieved data for READ operations, or null for other operations
     * @throws IllegalStateException If attempting to retrieve data from a failed operation
     */
    public T getData() {
        if (!success) {
            throw new IllegalStateException("Cannot retrieve data from a failed operation.");
        }
        return data;
    }

    /**
     * Returns the type of operation that was performed.
     *
     * @return The operation type (READ, WRITE, DELETE)
     */
    public OperationType getOperationType() {
        return operationType;
    }

    /**
     * Returns the unique identifier of the resource involved in the operation.
     *
     * @return The UUID of the resource
     */
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Returns the file metadata for unstructured data operations.
     *
     * @return The file metadata for unstructured data operations
     * @throws IllegalStateException If attempting to retrieve file info for non-READ/WRITE operations
     */
    public ObjectFileInfo getFileInfo() {
        if (operationType != OperationType.READ && operationType != OperationType.WRITE) {
            throw new IllegalStateException("FileInfo is only available for READ or WRITE operations.");
        }
        return fileInfo;
    }

    /**
     * Builder class for constructing immutable StorageResponse objects with validation.
     * Implements the Builder pattern to allow for flexible object creation with
     * validation upon build.
     *
     * @param <T> The type of data being returned
     */
    public static class Builder<T> {
        private boolean success;
        private String message;
        private OperationType operationType;
        private UUID uuid;
        private T data;
        private ObjectFileInfo fileInfo;

        /**
         * Private constructor for builder, use factory methods to create.
         */
        private Builder() {
        }

        /**
         * Sets the success status of the response.
         *
         * @param success Whether the operation was successful
         * @return This builder for method chaining
         */
        public Builder<T> success(boolean success) {
            this.success = success;
            return this;
        }

        /**
         * Sets the descriptive message of the response.
         *
         * @param message A message describing the operation outcome
         * @return This builder for method chaining
         */
        public Builder<T> message(String message) {
            this.message = message;
            return this;
        }

        /**
         * Sets the data to be returned. Should only be used for READ operations.
         *
         * @param data The data retrieved from storage
         * @return This builder for method chaining
         */
        public Builder<T> data(T data) {
            this.data = data;
            return this;
        }

        /**
         * Sets the operation type for this response.
         *
         * @param operationType The type of storage operation
         * @return This builder for method chaining
         */
        public Builder<T> operationType(OperationType operationType) {
            this.operationType = operationType;
            return this;
        }

        /**
         * Sets the UUID of the resource involved in the operation.
         *
         * @param uuid The unique identifier of the resource
         * @return This builder for method chaining
         */
        public Builder<T> uuid(UUID uuid) {
            this.uuid = uuid;
            return this;
        }

        /**
         * Sets the file metadata. Should only be used for unstructured READ operations
         * or for WRITE operations with unstructured data.
         *
         * @param fileInfo Metadata about the file for unstructured storage
         * @return This builder for method chaining
         */
        public Builder<T> fileInfo(ObjectFileInfo fileInfo) {
            this.fileInfo = fileInfo;
            return this;
        }

        /**
         * Builds and validates the StorageResponse object.
         * <p>
         * Validates that:
         * 1. Required fields are present (operationType, message, UUID)
         * 2. Data is only provided for READ operations
         * 3. FileInfo is only provided for unstructured READ operations (data is InputStream for unstructured)
         * or for WRITE operations with unstructured data
         * 4. Successful READ operations must have non-null data
         *
         * @return A validated, immutable StorageResponse object
         * @throws IllegalStateException    If required fields are missing
         * @throws IllegalArgumentException If field combinations are invalid
         */
        public StorageResponse<T> build() {
            // 1. Validate required fields: success, message, OperationType, UUID
            if (operationType == null) {
                throw new IllegalStateException("OperationType must be set for StorageResponse.");
            }
            if (message == null) {
                throw new IllegalStateException("Message must be set for StorageResponse.");
            }
            if (uuid == null) {
                throw new IllegalStateException("UUID must be set for StorageResponse.");
            }

            // 2. Validate that data is only available for READ operations
            if (operationType != OperationType.READ && data != null) {
                throw new IllegalArgumentException("Data can only be provided for READ operations.");
            }

            // 3. Validate that fileInfo is only available for unstructured READ operations (data is InputStream for unstructured)
            // or for WRITE operations with unstructured data
            if (fileInfo != null) {
                if (operationType != OperationType.READ && operationType != OperationType.WRITE) {
                    throw new IllegalArgumentException("FileInfo can only be provided for READ or WRITE operations.");
                }
                if (operationType == OperationType.READ && !(data instanceof java.io.InputStream)) {
                    throw new IllegalArgumentException("FileInfo can only be provided for unstructured READ operations.");
                }
            }

            // 4. Validate that data is not null for successful READ operations
            if (operationType == OperationType.READ && success && data == null) {
                throw new IllegalArgumentException("Data cannot be null for successful READ operations.");
            }

            return new StorageResponse<>(success, message, data, operationType, uuid, fileInfo);
        }
    }
}