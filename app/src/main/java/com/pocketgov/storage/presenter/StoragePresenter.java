package com.pocketgov.storage.presenter;

import com.pocketgov.repository.datastructured.common.DataStorageRepository;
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
 * @author Zerun Li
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
            // Use the failure factory method
            return StorageResponse.failure("Request cannot be null", OperationType.UNKNOWN, null);
        }

        StorageType storageType = request.getStorageType();
        OperationType operationType = request.getOperationType();
        UUID uuid = request.getUuid();
        T data = request.getData();
        Type classType = request.getClassType();
        ObjectFileInfo requestFileInfo = request.getFileInfo();

        try {
            switch (storageType) {
                case STRUCTURED:
                    if (dataStorageRepository == null) {
                        throw new IllegalStateException("DataStorageRepository not initialized");
                    }
                    switch (operationType) {
                        case READ:
                            if (classType == null) {
                                throw new IllegalArgumentException("Class type must be provided for structured data operations");
                            }
                            // Use the class type to read the data
                            T readData = dataStorageRepository.read(uuid, classType);
                            // Use successRead with readData
                            return (StorageResponse<T>) StorageResponse.successRead("Successfully read structured data", readData, uuid);
                        case WRITE:
                            if (data == null) {
                                throw new IllegalArgumentException("Data must be provided for write operations");
                            }
                            // Use the class type to write the data
                            dataStorageRepository.write(uuid, data);
                            // Use successWrite
                            return StorageResponse.successWrite("Successfully wrote structured data", uuid);

                        case DELETE:
                            if (uuid == null) {
                                throw new IllegalArgumentException("UUID must be provided for delete operations");
                            }
                            // Use the class type to delete the data
                            boolean deleted = dataStorageRepository.delete(uuid);
                            // Use successDelete/failure
                            return deleted ?
                                    StorageResponse.successDelete("Successfully deleted structured data", uuid) :
                                    StorageResponse.failure("Failed to delete structured data", operationType, uuid);
                        default:
                            throw new UnsupportedOperationException("Unsupported operation type: " + operationType);
                    }
                case UNSTRUCTURED:
                    if (objectStorageRepository == null) {
                        throw new IllegalStateException("ObjectStorageRepository not initialized");
                    }
                    switch (operationType) {
                        case READ:
                            InputStream inputStream = objectStorageRepository.loadFile(uuid);
                            // Also retrieve FileInfo
                            Optional<ObjectFileInfo> fileInfoOpt = objectStorageRepository.getFileInfo(uuid);
                            if (!fileInfoOpt.isPresent()) {
                                // File content exists but metadata is missing?
                                throw new ObjectStorageException("Unable to retrieve file metadata for UUID: " + uuid);
                            }
                            // Use successRead with retrieved fileInfo
                            return (StorageResponse<T>) StorageResponse.successRead("Successfully read unstructured data", inputStream, uuid, fileInfoOpt.get());
                        case WRITE:
                            // Request builder has already verified that data is InputStream and requestFileInfo is not null
                            InputStream contentStream = (InputStream) data;
                            // Call saveFile with requestFileInfo and contentStream
                            ObjectFileInfo savedInfo = objectStorageRepository.saveFile(requestFileInfo, contentStream);
                            // Use successWrite, return saved fileInfo
                            return (StorageResponse<T>) StorageResponse.successWrite("Successfully wrote unstructured data", uuid, savedInfo);
                        case DELETE:
                            boolean fileDeleted = objectStorageRepository.deleteFile(uuid);
                            // Use successDelete/failure
                            return fileDeleted ?
                                    (StorageResponse<T>) StorageResponse.successDelete("Successfully deleted unstructured data", uuid) :
                                    StorageResponse.failure("Failed to delete unstructured data", operationType, uuid);
                        default:
                            throw new UnsupportedOperationException("Unsupported operation type: " + operationType);
                    }
                default:
                    throw new IllegalArgumentException("Unsupported storage type: " + storageType);
            }
        } catch (Exception e) {
            // Use unified failure factory method
            String errorMessage = "Operation failed: " + e.getMessage();
            return StorageResponse.failure(errorMessage, operationType, uuid);
        }
    }
}