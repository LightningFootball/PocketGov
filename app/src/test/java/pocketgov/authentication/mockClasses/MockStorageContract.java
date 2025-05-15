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
 * 模拟实现StorageContract接口，用于测试认证功能
 */
public class MockStorageContract implements StorageContract<Object> {
    private final Map<UUID, Object> mockStorage = new HashMap<>();
    private boolean shouldFailNextOperation = false;

    @Override
    public <T> StorageResponse<T> executeRequest(StorageRequest<T> request) {
        if (shouldFailNextOperation) {
            shouldFailNextOperation = false;
            return StorageResponse.failure("模拟操作失败", request.getOperationType(), request.getUuid());
        }

        OperationType operation = request.getOperationType();
        UUID uuid = request.getUuid();

        switch (operation) {
            case READ:
                if (mockStorage.containsKey(uuid)) {
                    try {
                        @SuppressWarnings("unchecked")
                        T data = (T) mockStorage.get(uuid);
                        return StorageResponse.successRead("读取成功", data, uuid);
                    } catch (ClassCastException e) {
                        return StorageResponse.failure("类型转换失败", operation, uuid);
                    }
                } else {
                    return StorageResponse.failure("找不到数据", operation, uuid);
                }
            case WRITE:
                mockStorage.put(uuid, request.getData());
                return StorageResponse.successWrite("写入成功", uuid);
            case DELETE:
                boolean removed = mockStorage.remove(uuid) != null;
                return StorageResponse.successDelete(removed ? "删除成功" : "找不到要删除的数据", uuid);
            default:
                return StorageResponse.failure("不支持的操作类型", operation, uuid);
        }
    }

    /**
     * 设置下一次操作应该失败
     */
    public void setNextOperationToFail() {
        shouldFailNextOperation = true;
    }

    /**
     * 添加测试用户列表
     * @param uuid 用于存储的UUID
     * @param users 用户列表
     */
    public void addUserListToStorage(UUID uuid, List<User> users) {
        mockStorage.put(uuid, new ArrayList<>(users)); // 存储副本以避免外部引用修改
    }

    /**
     * 清除所有模拟存储数据
     */
    public void clearStorage() {
        mockStorage.clear();
    }
} 