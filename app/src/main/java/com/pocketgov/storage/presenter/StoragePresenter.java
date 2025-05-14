package com.pocketgov.storage.presenter;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import com.pocketgov.repository.datastructured.file.FileDataStorageRepository;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.util.StorageFactory;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Optional;
import java.util.UUID;

/**
 * This class is responsible for implementing storage routing logic.
 * It serves as a mediator between client code and storage repositories,
 * handling both structured data and unstructured object storage.
 * The presenter follows a request-response pattern to provide a unified
 * interface for various storage operations.
 *
 * @author Zerun Li @u8014096
 */
public class StoragePresenter<T> implements StorageContract<T> {

    private final DataStorageRepository dataStorageRepository;
    private final ObjectStorageRepository objectStorageRepository;

    /**
     * Constructs a StoragePresenter, obtaining repository instances from the StorageFactory.
     * The repositories are initialized for handling structured and unstructured data operations.
     */
    public StoragePresenter() {
        this.dataStorageRepository = StorageFactory.getDataStorageRepository();
        this.objectStorageRepository = StorageFactory.getObjectStorageRepository();
    }

    /**
     * Executes a storage request based on the provided details.
     * This method routes the request to the appropriate repository based on the storage type
     * and applies the requested operation (read, write, delete).
     *
     * @param <T> The type of data being stored or retrieved
     * @param request The storage request containing operation details, data, and metadata
     * @return A StorageResponse object containing the result of the operation, with appropriate
     *         success or failure information
     */
    @Override
    public <T> StorageResponse<T> executeRequest(StorageRequest<T> request) {
        if (request == null) {
            return StorageResponse.failure("Request cannot be null", OperationType.UNKNOWN, null);
        }

        StorageType storageType = request.getStorageType();
        OperationType operationType = request.getOperationType();
        UUID uuid = request.getUuid();
        T data = request.getData();
        Type classType = request.getClassType();
        ObjectFileInfo requestFileInfo = request.getFileInfo();
        FileType structuredWriteType = request.getStructuredWriteType();

        try {
            switch (storageType) {
                case STRUCTURED:
                    if (dataStorageRepository == null) {
                        return StorageResponse.failure("DataStorageRepository not initialized", operationType, uuid);
                    }
                    switch (operationType) {
                        case READ:
                            if (uuid == null) {
                                return StorageResponse.failure("UUID must be provided for structured read operations", operationType, null);
                            }
                            if (classType == null) {
                                return StorageResponse.failure("Class type must be provided for structured read operations", operationType, uuid);
                            }
                            T readData = dataStorageRepository.read(uuid, classType);
                            if (readData != null) {
                                return (StorageResponse<T>) StorageResponse.successRead("Successfully read structured data", readData, uuid);
                            } else {
                                return StorageResponse.failure("Structured data not found for UUID: " + uuid, operationType, uuid);
                            }
                        case WRITE:
                            if (uuid == null) {
                                return StorageResponse.failure("UUID must be provided for structured write operations", operationType, null);
                            }
                            if (data == null) {
                                return StorageResponse.failure("Data must be provided for structured write operations", operationType, uuid);
                            }
                            
                            // Select which write method to use based on whether a structured data write format is specified
                            boolean success;
                            if (dataStorageRepository instanceof FileDataStorageRepository && structuredWriteType != null) {
                                // Use the specified file format (JSON or XML)
                                FileDataStorageRepository fileRepo = (FileDataStorageRepository) dataStorageRepository;
                                success = fileRepo.write(uuid, data, structuredWriteType);
                            } else {
                                // Use the default format (JSON)
                                success = dataStorageRepository.write(uuid, data);
                            }
                            
                            return success ?
                                    StorageResponse.successWrite("Successfully wrote structured data", uuid) :
                                    StorageResponse.failure("Failed to write structured data for UUID: " + uuid, operationType, uuid);

                        case DELETE:
                            if (uuid == null) {
                                return StorageResponse.failure("UUID must be provided for structured delete operations", operationType, null);
                            }
                            boolean deleted = dataStorageRepository.delete(uuid);
                            return deleted ?
                                    StorageResponse.successDelete("Successfully deleted structured data", uuid) :
                                    StorageResponse.failure("Failed to delete structured data for UUID: " + uuid, operationType, uuid);
                        default:
                            return StorageResponse.failure("Unsupported structured operation type: " + operationType, operationType, uuid);
                    }
                case UNSTRUCTURED:
                    if (objectStorageRepository == null) {
                        return StorageResponse.failure("ObjectStorageRepository not initialized", operationType, uuid);
                    }
                    switch (operationType) {
                        case READ:
                            if (uuid == null) {
                                return StorageResponse.failure("UUID must be provided for unstructured read operations", operationType, null);
                            }
                            InputStream inputStream = objectStorageRepository.loadFile(uuid);
                            if (inputStream == null) {
                                return StorageResponse.failure("Unstructured data (file content) not found for UUID: " + uuid, operationType, uuid);
                            }
                            Optional<ObjectFileInfo> fileInfoOpt = objectStorageRepository.getFileInfo(uuid);
                            if (!fileInfoOpt.isPresent()) {
                                // In this case, we've successfully opened the file stream but can't get its metadata.
                                // We could consider closing the inputStream here to avoid resource leaks,
                                // but for now we'll just return a failure response.
                                return StorageResponse.failure("Unable to retrieve file metadata for UUID: " + uuid, operationType, uuid);
                            }
                            return (StorageResponse<T>) StorageResponse.successRead("Successfully read unstructured data", inputStream, uuid, fileInfoOpt.get());
                        case WRITE:
                            if (uuid == null) {
                                // UUID might be generated by saveFile if not provided, depends on repository impl.
                                // Assuming UUID is required in the request for now.
                                return StorageResponse.failure("UUID must be provided for unstructured write operations", operationType, null);
                            }
                            if (requestFileInfo == null) {
                                return StorageResponse.failure("FileInfo must be provided for unstructured write operations", operationType, uuid);
                            }
                            if (data == null || !(data instanceof InputStream)) {
                                return StorageResponse.failure("Data (InputStream) must be provided for unstructured write operations", operationType, uuid);
                            }
                            InputStream contentStream = (InputStream) data;
                            ObjectFileInfo savedInfo = objectStorageRepository.saveFile(requestFileInfo, contentStream);
                            // Assuming saveFile returns non-null on success
                            return (StorageResponse<T>) StorageResponse.successWrite("Successfully wrote unstructured data", uuid, savedInfo);
                        case DELETE:
                            if (uuid == null) {
                                return StorageResponse.failure("UUID must be provided for unstructured delete operations", operationType, null);
                            }
                            boolean fileDeleted = objectStorageRepository.deleteFile(uuid);
                            return fileDeleted ?
                                    (StorageResponse<T>) StorageResponse.successDelete("Successfully deleted unstructured data", uuid) :
                                    StorageResponse.failure("Failed to delete unstructured data for UUID: " + uuid, operationType, uuid);
                        default:
                            return StorageResponse.failure("Unsupported unstructured operation type: " + operationType, operationType, uuid);
                    }
                default:
                    // Should not happen if StorageType enum is exhaustive
                    return StorageResponse.failure("Unsupported storage type: " + storageType, operationType, uuid);
            }
        } catch (ObjectStorageException | IllegalStateException | IllegalArgumentException e) {
            // Catch specific, expected exceptions for clearer failure reasons
            String errorMessage = "Operation failed due to error: " + e.getMessage();
            System.err.println(errorMessage);
            e.printStackTrace(); // Log stack trace for debugging
            return StorageResponse.failure(errorMessage, operationType, uuid);
        } catch (Exception e) {
            // Catch broader exceptions as a fallback
            String errorMessage = "An unexpected error occurred during operation: " + e.getMessage();
            System.err.println(errorMessage);
            e.printStackTrace(); // Log stack trace for debugging
            return StorageResponse.failure(errorMessage, operationType, uuid);
        }
    }
}