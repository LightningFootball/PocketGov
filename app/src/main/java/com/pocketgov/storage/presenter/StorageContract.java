package com.pocketgov.storage.presenter;

import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;

/**
 * Storage service contract interface that defines unified standards for storage operations.
 * This interface provides an abstraction layer for storage operations, allowing clients to
 * handle reading, writing, and deleting structured and unstructured data in a unified way,
 * without needing to understand implementation details.
 * <p>
 * Classes implementing this interface should be able to correctly route to the corresponding
 * storage repository implementation based on the storage type and operation type specified
 * in the {@link StorageRequest}, and return an appropriate {@link StorageResponse}.
 *
 * @author Zerun Li @u8014096
 * @see StoragePresenter The primary implementation of this interface
 * @see com.pocketgov.storage.model.StorageRequest Storage request model
 * @see com.pocketgov.storage.model.StorageResponse Storage response model
 */
public interface StorageContract<T> {

    /**
     * Executes a storage request operation and returns the corresponding response.
     * <p>
     * This method routes the request to the appropriate storage repository implementation
     * based on the storage type (structured/unstructured) and operation type (read/write/delete)
     * specified in the request, and performs the required operation. The method handles various
     * possible exception scenarios and returns the results wrapped in a {@link StorageResponse} object.
     *
     * @param <T>     The type of data being operated on, typically {@link com.pocketgov.repository.datastructured.common.DataRecord}
     *                for structured data, or {@link java.io.InputStream} for unstructured data
     * @param request The request object containing all information needed for the storage operation, must not be null
     * @return A response object containing the operation result, status, and relevant metadata
     * @throws IllegalArgumentException      If the request parameters do not meet requirements
     * @throws IllegalStateException         If the storage repository is not properly initialized
     * @throws UnsupportedOperationException If an unsupported operation type or storage type is requested
     */
    <T> StorageResponse<T> executeRequest(StorageRequest<T> request);
}