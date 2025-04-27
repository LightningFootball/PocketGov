package com.pocketgov.repository.objectstorage.local;

import android.util.Log;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 本地文件系统的对象存储实现
 *
 * @author Zerun Li
 */
public class LocalStorageRepository implements ObjectStorageRepository {
    private static final String TAG = "LocalStorageRepository";

    // 存储区域名称
    private static final String FILES_DIR = "files";
    private static final String METADATA_DIR = "metadata";
    private static final int BUFFER_SIZE = 8192;

    private final File filesDirectory;
    private final File metadataDirectory;

    public LocalStorageRepository() {
        File baseDir = LocalStorageConfig.getBaseDirectory();
        this.filesDirectory = new File(baseDir, FILES_DIR);
        this.metadataDirectory = new File(baseDir, METADATA_DIR);

        // 确保目录存在
        if (!filesDirectory.exists()) {
            filesDirectory.mkdirs();
        }

        if (!metadataDirectory.exists()) {
            metadataDirectory.mkdirs();
        }
    }

    @Override
    public ObjectFileInfo saveFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException {
        UUID fileId = fileInfo.getId();
        File targetFile = getFileForId(fileId);
        File metaFile = getMetadataFileForId(fileId);

        try {
            // 保存文件内容
            saveFileContent(content, targetFile);

            // 保存元数据
            saveMetadata(fileInfo, metaFile);

            return fileInfo;
        } catch (IOException e) {
            throw new ObjectStorageException("保存文件失败: " + fileId, e);
        }
    }

    @Override
    public InputStream loadFile(UUID fileId) throws ObjectStorageException {
        File file = getFileForId(fileId);

        if (!file.exists()) {
            throw new ObjectStorageException("文件不存在: " + fileId);
        }

        try {
            return new BufferedInputStream(new FileInputStream(file));
        } catch (FileNotFoundException e) {
            throw new ObjectStorageException("加载文件失败: " + fileId, e);
        }
    }

    @Override
    public Optional<ObjectFileInfo> getFileInfo(UUID fileId) throws ObjectStorageException {
        File metaFile = getMetadataFileForId(fileId);

        if (!metaFile.exists()) {
            return Optional.empty();
        }

        try {
            ObjectFileInfo fileInfo = loadMetadata(metaFile);
            return Optional.of(fileInfo);
        } catch (IOException | JSONException e) {
            throw new ObjectStorageException("获取文件信息失败: " + fileId, e);
        }
    }

    @Override
    public boolean deleteFile(UUID fileId) throws ObjectStorageException {
        File file = getFileForId(fileId);
        File metaFile = getMetadataFileForId(fileId);

        boolean fileDeleted = !file.exists() || file.delete();
        boolean metaDeleted = !metaFile.exists() || metaFile.delete();

        if (!fileDeleted || !metaDeleted) {
            throw new ObjectStorageException("删除文件失败: " + fileId);
        }

        return true;
    }

    @Override
    public boolean fileExists(UUID fileId) throws ObjectStorageException {
        File file = getFileForId(fileId);
        File metaFile = getMetadataFileForId(fileId);

        return file.exists() && metaFile.exists();
    }

    @Override
    public ObjectFileInfo updateFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException {
        UUID fileId = fileInfo.getId();

        if (!fileExists(fileId)) {
            throw new ObjectStorageException("文件不存在，无法更新: " + fileId);
        }

        // 更新文件内容和元数据
        try {
            // 更新文件内容
            File targetFile = getFileForId(fileId);
            saveFileContent(content, targetFile);

            // 更新元数据（修改时间等）
            ObjectFileInfo updatedInfo = ObjectFileInfo.builder(
                            fileInfo.getId(),
                            fileInfo.getName(),
                            targetFile.length(),
                            fileInfo.getType(),
                            fileInfo.getCreatedTime(),
                            fileInfo.getVersion() + 1
                    )
                    .withModifiedTime(Instant.now())
                    .withMetadata(fileInfo.getMetadata())
                    .build();

            File metaFile = getMetadataFileForId(fileId);
            saveMetadata(updatedInfo, metaFile);

            return updatedInfo;
        } catch (IOException e) {
            throw new ObjectStorageException("更新文件失败: " + fileId, e);
        }
    }

    @Override
    public ObjectFileInfo updateMetadata(UUID fileId, Map<String, String> metadata) throws ObjectStorageException {
        Optional<ObjectFileInfo> existing = getFileInfo(fileId);

        if (!existing.isPresent()) {
            throw new ObjectStorageException("文件不存在，无法更新元数据: " + fileId);
        }

        ObjectFileInfo existingInfo = existing.get();

        // 创建新的文件信息对象，更新元数据
        ObjectFileInfo.Builder builder = ObjectFileInfo.builder(
                existingInfo.getId(),
                existingInfo.getName(),
                existingInfo.getSize(),
                existingInfo.getType(),
                existingInfo.getCreatedTime(),
                existingInfo.getVersion()
        );

        // 添加元数据
        builder.withMetadata(metadata)
                .withModifiedTime(Instant.now());

        if (existingInfo.getModifiedTime() != null) {
            builder.withModifiedTime(existingInfo.getModifiedTime());
        }

        ObjectFileInfo updatedInfo = builder.build();

        try {
            File metaFile = getMetadataFileForId(fileId);
            saveMetadata(updatedInfo, metaFile);
            return updatedInfo;
        } catch (IOException e) {
            throw new ObjectStorageException("更新元数据失败: " + fileId, e);
        }
    }

    // 辅助方法

    private File getFileForId(UUID id) {
        return new File(filesDirectory, id.toString());
    }

    private File getMetadataFileForId(UUID id) {
        return new File(metadataDirectory, id.toString() + ".json");
    }

    private void saveFileContent(InputStream content, File targetFile) throws IOException {
        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(targetFile))) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = content.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        }
    }

    private void saveMetadata(ObjectFileInfo fileInfo, File metaFile) throws IOException {
        JSONObject json = new JSONObject();

        try {
            json.put("id", fileInfo.getId().toString());
            json.put("name", fileInfo.getName());
            json.put("size", fileInfo.getSize());
            json.put("type", fileInfo.getType().name());
            json.put("createdTime", fileInfo.getCreatedTime().toString());
            json.put("version", fileInfo.getVersion());

            if (fileInfo.getModifiedTime() != null) {
                json.put("modifiedTime", fileInfo.getModifiedTime().toString());
            }

            // 添加元数据
            JSONObject metadataJson = new JSONObject();
            for (Map.Entry<String, String> entry : fileInfo.getMetadata().entrySet()) {
                metadataJson.put(entry.getKey(), entry.getValue());
            }
            json.put("metadata", metadataJson);

            try (FileOutputStream out = new FileOutputStream(metaFile)) {
                out.write(json.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (JSONException e) {
            throw new IOException("创建元数据JSON失败", e);
        }
    }

    private ObjectFileInfo loadMetadata(File metaFile) throws IOException, JSONException {
        StringBuilder content = new StringBuilder();
        try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(metaFile))) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                content.append(new String(buffer, 0, bytesRead, StandardCharsets.UTF_8));
            }
        }

        JSONObject json = new JSONObject(content.toString());

        UUID id = UUID.fromString(json.getString("id"));
        String name = json.getString("name");
        long size = json.getLong("size");
        FileType type = FileType.valueOf(json.getString("type"));
        Instant createdTime = Instant.parse(json.getString("createdTime"));
        int version = json.getInt("version");

        ObjectFileInfo.Builder builder = ObjectFileInfo.builder(
                id, name, size, type, createdTime, version
        );

        // 如果有修改时间，则添加
        if (json.has("modifiedTime")) {
            builder.withModifiedTime(Instant.parse(json.getString("modifiedTime")));
        }

        // 添加元数据
        if (json.has("metadata")) {
            JSONObject metadataJson = json.getJSONObject("metadata");
            Map<String, String> metadata = new HashMap<>();

            Iterator<String> keys = metadataJson.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                metadata.put(key, metadataJson.getString(key));
            }

            builder.withMetadata(metadata);
        }

        return builder.build();
    }
}