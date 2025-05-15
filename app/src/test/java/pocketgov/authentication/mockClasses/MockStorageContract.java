package pocketgov.authentication.mockClasses;

import com.pocketgov.authentication.model.User;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.presenter.StorageContract;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Mock implementation of StorageContract interface, used for testing authentication functionality
 * 
 * @author Zerun Li @u8014096
 */
public class MockStorageContract implements StorageContract<Object> {
    private final Map<UUID, Object> mockStorage = new HashMap<>();
    private boolean shouldFailNextOperation = false;

    @Override
    public <T> StorageResponse<T> executeRequest(StorageRequest<T> request) {
        if (shouldFailNextOperation) {
            shouldFailNextOperation = false;
            return StorageResponse.failure("Mock operation failed", request.getOperationType(), request.getUuid());
        }

        OperationType operation = request.getOperationType();
        UUID uuid = request.getUuid();

        switch (operation) {
            case READ:
                if (mockStorage.containsKey(uuid)) {
                    try {
                        @SuppressWarnings("unchecked")
                        T data = (T) mockStorage.get(uuid);
                        return StorageResponse.successRead("Read success", data, uuid);
                    } catch (ClassCastException e) {
                        return StorageResponse.failure("Type conversion failed", operation, uuid);
                    }
                } else {
                    return StorageResponse.failure("Data not found", operation, uuid);
                }
            case WRITE:
                mockStorage.put(uuid, request.getData());
                return StorageResponse.successWrite("Write success", uuid);
            case DELETE:
                boolean removed = mockStorage.remove(uuid) != null;
                return StorageResponse.successDelete(removed ? "Delete success" : "Data not found", uuid);
            default:
                return StorageResponse.failure("Unsupported operation type", operation, uuid);
        }
    }

    /**
     * Set the next operation to fail
     */
    public void setNextOperationToFail() {
        shouldFailNextOperation = true;
    }

    /**
     * Add test user list
     * @param uuid UUID for storage
     * @param users user list
     */
    public void addUserListToStorage(UUID uuid, List<User> users) {
        mockStorage.put(uuid, new ArrayList<>(users)); // Store a copy to avoid external reference modification
    }

    /**
     * Clear all mock storage data
     */
    public void clearStorage() {
        mockStorage.clear();
    }
} 