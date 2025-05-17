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
 * Mock object storage repository implementation for testing
 * <p>
 * This class provides an in-memory storage implementation for unit testing
 *
 * @author Zerun Li
 */
public class MockObjectStorageRepository implements ObjectStorageRepository {

    private final Map<UUID, ObjectFileInfo> fileInfoMap = new HashMap<>();
    private final Map<UUID, byte[]> fileContentsMap = new HashMap<>();

    @Override
    public ObjectFileInfo saveFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException {
        UUID fileId = fileInfo.getUuid();
        try {
            // Save file content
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
            throw new ObjectStorageException("Failed to save file: " + e.getMessage(), e);
        }
    }

    @Override
    public InputStream loadFile(UUID fileId) throws ObjectStorageException {
        if (!fileContentsMap.containsKey(fileId)) {
            throw new ObjectStorageException("File not found: " + fileId);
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
            throw new ObjectStorageException("File to be updated not found: " + fileId);
        }
        
        try {
            // Update file content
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
            throw new ObjectStorageException("Failed to update file: " + e.getMessage(), e);
        }
    }

    @Override
    public ObjectFileInfo updateMetadata(UUID fileId, Map<String, String> metadata) throws ObjectStorageException {
        if (!fileInfoMap.containsKey(fileId)) {
            throw new ObjectStorageException("File for metadata update not found: " + fileId);
        }
        
        ObjectFileInfo fileInfo = fileInfoMap.get(fileId);
        Map<String, String> updatedMetadata = new HashMap<>(fileInfo.getMetadata());
        updatedMetadata.putAll(metadata);
        
        // Create updated file info object using builder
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
    
    // Helper methods for testing
    public void clear() {
        fileInfoMap.clear();
        fileContentsMap.clear();
    }
    
    public int getStoredFileCount() {
        return fileContentsMap.size();
    }
} 