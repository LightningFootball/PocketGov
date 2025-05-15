package pocketgov.repository.mockClasses;

import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 模拟对象存储仓库实现，用于测试
 * <p>
 * 这个类提供了一个内存中的存储实现，可以用于单元测试
 *
 * @author 测试团队
 */
public class MockObjectStorageRepository implements ObjectStorageRepository {

    private final Map<UUID, ObjectFileInfo> fileInfoMap = new HashMap<>();
    private final Map<UUID, byte[]> fileContentsMap = new HashMap<>();

    @Override
    public ObjectFileInfo saveFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException {
        UUID fileId = fileInfo.getUuid();
        try {
            // 保存文件内容
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = content.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            fileContentsMap.put(fileId, outputStream.toByteArray());
            fileInfoMap.put(fileId, fileInfo);
            return fileInfo;
        } catch (IOException e) {
            throw new ObjectStorageException("保存文件失败: " + e.getMessage(), e);
        }
    }

    @Override
    public InputStream loadFile(UUID fileId) throws ObjectStorageException {
        if (!fileContentsMap.containsKey(fileId)) {
            throw new ObjectStorageException("文件不存在: " + fileId);
        }
        return new ByteArrayInputStream(fileContentsMap.get(fileId));
    }

    @Override
    public Optional<ObjectFileInfo> getFileInfo(UUID fileId) throws ObjectStorageException {
        return Optional.ofNullable(fileInfoMap.get(fileId));
    }

    @Override
    public boolean deleteFile(UUID fileId) throws ObjectStorageException {
        if (!fileContentsMap.containsKey(fileId)) {
            return false;
        }
        fileContentsMap.remove(fileId);
        fileInfoMap.remove(fileId);
        return true;
    }

    @Override
    public boolean fileExists(UUID fileId) throws ObjectStorageException {
        return fileContentsMap.containsKey(fileId);
    }

    @Override
    public ObjectFileInfo updateFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException {
        UUID fileId = fileInfo.getUuid();
        if (!fileContentsMap.containsKey(fileId)) {
            throw new ObjectStorageException("更新的文件不存在: " + fileId);
        }
        
        try {
            // 更新文件内容
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = content.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            fileContentsMap.put(fileId, outputStream.toByteArray());
            fileInfoMap.put(fileId, fileInfo);
            return fileInfo;
        } catch (IOException e) {
            throw new ObjectStorageException("更新文件失败: " + e.getMessage(), e);
        }
    }

    @Override
    public ObjectFileInfo updateMetadata(UUID fileId, Map<String, String> metadata) throws ObjectStorageException {
        if (!fileInfoMap.containsKey(fileId)) {
            throw new ObjectStorageException("要更新元数据的文件不存在: " + fileId);
        }
        
        ObjectFileInfo fileInfo = fileInfoMap.get(fileId);
        Map<String, String> updatedMetadata = new HashMap<>(fileInfo.getMetadata());
        updatedMetadata.putAll(metadata);
        
        // 使用构建器创建更新后的文件信息对象
        ObjectFileInfo updatedFileInfo = ObjectFileInfo.builder(
            fileInfo.getUuid(),
            fileInfo.getName(),
            fileInfo.getSize(),
            fileInfo.getFileType(),
            fileInfo.getCreatedTime(),
            fileInfo.getVersion()
        )
        .withModifiedTime(Instant.now())
        .withMetadata(updatedMetadata)
        .build();
        
        fileInfoMap.put(fileId, updatedFileInfo);
        return updatedFileInfo;
    }
    
    // 用于测试的辅助方法
    public void clear() {
        fileInfoMap.clear();
        fileContentsMap.clear();
    }
    
    public int getStoredFileCount() {
        return fileContentsMap.size();
    }
} 