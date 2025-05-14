package com.pocketgov.storage.model;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Use case: StorageRequest
 * // Writing structured data with XML format
 * StorageRequest<MyData> request = new StorageRequest.Builder<MyData>()
 *     .operationType(OperationType.WRITE)
 *     .storageType(StorageType.STRUCTURED)
 *     .uuid(UUID.randomUUID())
 *     .data(myData)
 *     .structuredWriteType(FileType.XML)
 *     .build();
 *
 * // Writing structured data with JSON format
 * StorageRequest<MyData> request = new StorageRequest.Builder<MyData>()
 *     .operationType(OperationType.WRITE)
 *     .storageType(StorageType.STRUCTURED)
 *     .uuid(UUID.randomUUID())
 *     .data(myData)
 *     .structuredWriteType(FileType.JSON)
 *     .build();
 *
 * // Reading structured data (auto-detect format)
 * StorageRequest<MyData> request = new StorageRequest.Builder<MyData>()
 *     .operationType(OperationType.READ)
 *     .storageType(StorageType.STRUCTURED)
 *     .uuid(uuid)
 *     .classType(MyData.class)
 *     .build();
 */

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
 * @author Zerun Li @u8014096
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
    // Only for STRUCTURED READ
    private final Type classType;
    // Only for UNSTRUCTURED WRITE
    private final ObjectFileInfo fileInfo;
    // Only for STRUCTURED WRITE, specify FileType.JSON or FileType.XML
    private final FileType structuredWriteType;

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
        this.classType = builder.classType;
        this.fileInfo = builder.fileInfo;
        this.structuredWriteType = builder.structuredWriteType;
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
     * Gets the class type for structured data, typically used for STRUCTURED data READ operations.
     *
     * @return The class type of the
     * data, or null if not applicable
     */
    public Type getClassType() {
        return classType;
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
     * Gets the structured data write format type (JSON or XML).
     * 
     * @return The FileType specifying the format to use for structured data write operations,
     *         or null if not specified (defaults to JSON)
     */
    public FileType getStructuredWriteType() {
        return structuredWriteType;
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
        private Type classType;
        private ObjectFileInfo fileInfo;
        private FileType structuredWriteType;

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
         * For STRUCTURED storage, data can be any instance of a class.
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
         * Sets the class type for structured data, required for READ operations.
         *
         * @param classType The class type of the data
         * @return This builder instance for method chaining
         */
        public Builder<T> classType(Type classType) {
            this.classType = classType;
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
         * Sets the structured data write format type (JSON or XML).
         * Only used for STRUCTURED WRITE operations.
         *
         * @param structuredWriteType The format type to use for writing structured data
         * @return This builder instance for method chaining
         */
        public Builder<T> structuredWriteType(FileType structuredWriteType) {
            this.structuredWriteType = structuredWriteType;
            return this;
        }

        /**
         * Builds and validates a StorageRequest instance based on the current builder state.
         * Performs comprehensive validation to ensure the request is properly configured:
         * - Validates required fields are present
         * - Ensures data is only provided for WRITE operations
         * - Ensures classType is only provided for STRUCTURED READ operations
         * - Ensures fileInfo is only provided for UNSTRUCTURED WRITE operations
         * - For UNSTRUCTURED WRITE, validates UUID consistency between request and fileInfo
         *
         * @return A properly configured and validated StorageRequest instance
         * @throws IllegalStateException If required fields are missing
         * @throws IllegalArgumentException If validation fails for various reasons
         */
        public StorageRequest<T> build() {
            // 1. Validate required fields
            if (operationType == null || storageType == null || uuid == null) {
                throw new IllegalStateException("OperationType, StorageType, and UUID must be set.");
            }

            // 2. Operation-specific validations
            // Validate READ operations
            if (operationType == OperationType.READ) {
                // READ operations should not have data
                if (data != null) {
                    throw new IllegalArgumentException("Data cannot be provided for READ operations.");
                }
                
                // STRUCTURED READ operations must have class type
                if (storageType == StorageType.STRUCTURED && classType == null) {
                    throw new IllegalArgumentException("Class type must be provided for STRUCTURED READ operations.");
                }
                
                // READ operations should not have file info
                if (fileInfo != null) {
                    throw new IllegalArgumentException("FileInfo cannot be provided for READ operations.");
                }
                
                // READ operations should not have structuredWriteType
                if (structuredWriteType != null) {
                    throw new IllegalArgumentException("StructuredWriteType cannot be provided for READ operations.");
                }
            }
            
            // Validate WRITE operations
            if (operationType == OperationType.WRITE) {
                // All WRITE operations must have data
                if (data == null) {
                    throw new IllegalArgumentException("Data must be provided for WRITE operations.");
                }
                
                // STRUCTURED WRITE specific validations
                if (storageType == StorageType.STRUCTURED) {
                    if (fileInfo != null) {
                        throw new IllegalArgumentException("FileInfo cannot be provided for STRUCTURED WRITE operations.");
                    }
                    
                    // Validate structuredWriteType if provided
                    if (structuredWriteType != null && 
                        structuredWriteType != FileType.JSON && 
                        structuredWriteType != FileType.XML) {
                        throw new IllegalArgumentException("StructuredWriteType must be either FileType.JSON or FileType.XML.");
                    }
                } else {
                    // UNSTRUCTURED WRITE does not use structuredWriteType
                    if (structuredWriteType != null) {
                        throw new IllegalArgumentException("StructuredWriteType cannot be provided for UNSTRUCTURED operations.");
                    }
                }
                
                // UNSTRUCTURED WRITE specific validations
                if (storageType == StorageType.UNSTRUCTURED) {
                    if (fileInfo == null) {
                        throw new IllegalArgumentException("For UNSTRUCTURED WRITE, fileInfo must be provided.");
                    }
                    if (!uuid.equals(fileInfo.getUuid())) {
                        throw new IllegalArgumentException("UUID in request must match UUID in fileInfo for UNSTRUCTURED WRITE.");
                    }
                }
            }
            
            // Validate DELETE operations
            if (operationType == OperationType.DELETE) {
                // DELETE operations should not have data
                if (data != null) {
                    throw new IllegalArgumentException("Data cannot be provided for DELETE operations.");
                }
                
                // DELETE operations should not have file info
                if (fileInfo != null) {
                    throw new IllegalArgumentException("FileInfo cannot be provided for DELETE operations.");
                }
                
                // DELETE operations should not have structuredWriteType
                if (structuredWriteType != null) {
                    throw new IllegalArgumentException("StructuredWriteType cannot be provided for DELETE operations.");
                }
            }

            return new StorageRequest<>(this);
        }
    }
}