package com.pocketgov.storage.presenter;

import com.pocketgov.repository.datastructured.common.DataRecord;
import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo; // 确保导入
import com.pocketgov.repository.objectstorage.common.ObjectStorageException; // 确保导入
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.util.StorageFactory;

import java.io.InputStream;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * This class is responsible for implementing storage routing logic.
 * It implements the StorageContract interface to handle storage requests.
 *
 * @author Zerun Li
 */
public class StoragePresenter implements StorageContract {

    private final DataStorageRepository dataStorageRepository;
    private final ObjectStorageRepository objectStorageRepository;

    /**
     * Constructs a StoragePresenter, obtaining repository instances from the StorageFactory.
     */
    public StoragePresenter() {
        this.dataStorageRepository = StorageFactory.getDataStorageRepository();
        this.objectStorageRepository = StorageFactory.getObjectStorageRepository();
    }

    /**
     * Executes a storage request based on the provided details.
     */
    @Override
    public <T> StorageResponse<T> executeRequest(StorageRequest<T> request) {
        if (request == null) {
            // Use the failure factory method
            return StorageResponse.failure("请求不能为空", OperationType.UNKNOWN, null); // Or a specific default type
        }

        StorageType storageType = request.getStorageType();
        OperationType operationType = request.getOperationType();
        UUID uuid = request.getUuid();
        T data = request.getData();
        ObjectFileInfo requestFileInfo = request.getFileInfo(); // 获取请求中的 fileInfo

        try {
            switch (storageType) {
                case STRUCTURED:
                    if (dataStorageRepository == null) {
                        throw new IllegalStateException("DataStorageRepository 未初始化");
                    }
                    switch (operationType) {
                        case READ:
                            Optional<DataRecord> recordOpt = dataStorageRepository.findByKey(uuid);
                            // 使用 successRead 工厂方法，fileInfo 为 null
                            return (StorageResponse<T>) StorageResponse.successRead("读取结构化数据成功", recordOpt.orElse(null), uuid, null);
                        case WRITE:
                            if (!(data instanceof DataRecord)) {
                                throw new IllegalArgumentException("结构化数据写入时，数据必须是 DataRecord 类型");
                            }
                            boolean saved = dataStorageRepository.save((DataRecord<?>) data);
                            // 使用 successWrite/failure 工厂方法，fileInfo 为 null
                            return saved ?
                                    (StorageResponse<T>) StorageResponse.successWrite("写入结构化数据成功", uuid, null) :
                                    StorageResponse.failure("写入结构化数据失败", operationType, uuid);
                        case DELETE:
                            boolean deleted = dataStorageRepository.delete(uuid);
                            // 使用 successDelete/failure 工厂方法
                            return deleted ?
                                    (StorageResponse<T>) StorageResponse.successDelete("删除结构化数据成功", uuid) :
                                    StorageResponse.failure("删除结构化数据失败", operationType, uuid);
                        default:
                            throw new UnsupportedOperationException("不支持的操作类型: " + operationType);
                    }
                case UNSTRUCTURED:
                    if (objectStorageRepository == null) {
                        throw new IllegalStateException("ObjectStorageRepository 未初始化");
                    }
                    switch (operationType) {
                        case READ:
                            InputStream inputStream = objectStorageRepository.loadFile(uuid);
                            // 同时获取 FileInfo
                            Optional<ObjectFileInfo> fileInfoOpt = objectStorageRepository.getFileInfo(uuid);
                            if (!fileInfoOpt.isPresent()) {
                                // 文件内容存在但元数据丢失？或者 loadFile 应该先检查？
                                // 这里假设如果 loadFile 成功，getFileInfo 也应该成功
                                // 如果 getFileInfo 可能失败，需要更复杂的错误处理
                                throw new ObjectStorageException("无法获取文件元数据: " + uuid);
                            }
                            // 使用 successRead，传入获取到的 fileInfo
                            return (StorageResponse<T>) StorageResponse.successRead("读取非结构化数据成功", inputStream, uuid, fileInfoOpt.get());
                        case WRITE:
                            // Request builder 已经验证过 data 是 InputStream 且 requestFileInfo 不为 null
                            InputStream contentStream = (InputStream) data;
                            // 调用 saveFile，传入 requestFileInfo 和 contentStream
                            ObjectFileInfo savedInfo = objectStorageRepository.saveFile(requestFileInfo, contentStream);
                            // 使用 successWrite，返回保存后的 fileInfo
                            return (StorageResponse<T>) StorageResponse.successWrite("写入非结构化数据成功", uuid, savedInfo);
                        case DELETE:
                            boolean fileDeleted = objectStorageRepository.deleteFile(uuid);
                            // 使用 successDelete/failure
                            return fileDeleted ?
                                    (StorageResponse<T>) StorageResponse.successDelete("删除非结构化数据成功", uuid) :
                                    StorageResponse.failure("删除非结构化数据失败", operationType, uuid);
                        default:
                            throw new UnsupportedOperationException("不支持的操作类型: " + operationType);
                    }
                default:
                    throw new IllegalArgumentException("不支持的存储类型: " + storageType);
            }
        } catch (Exception e) {
            // 使用统一的 failure 工厂方法
            String errorMessage = "操作失败: " + e.getMessage();
            return StorageResponse.failure(errorMessage, operationType, uuid);
        }
    }
}