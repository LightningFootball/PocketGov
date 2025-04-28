package com.pocketgov.repository.datastructured.file;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.pocketgov.repository.FileType;
import com.pocketgov.repository.datastructured.common.DataRecord;
import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.local.LocalStorageConfig;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * JSON文件存储实现
 * 提供对DataRecord的结构化文件存储支持
 */
public class FileDataStorageRepository implements DataStorageRepository {
    private static final String TAG = "FileDataStorageRepo";

    private final Context context;
    private final Gson gson;
    private final ObjectStorageRepository objectStorage;
    private final Map<UUID, File> fileMap;
    private final Map<String, Class<?>> typeMap;

    /**
     * 构造函数
     */
    public FileDataStorageRepository() {
        try {
            // 检查配置是否已初始化
            FileStorageConfig.getDataDirectory();
        } catch (IllegalStateException e) {
            throw new IllegalStateException("使用 FileDataStorageRepository 前必须先初始化 FileStorageConfig");
        }

        // 初始化GSON序列化工具
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Instant.class, new InstantTypeAdapter())
                .setPrettyPrinting()
                .create();

        // 获取应用上下文
        this.context = FileStorageConfig.getContext();

        // 初始化对象存储
        this.objectStorage = new LocalStorageRepository();
        this.fileMap = new HashMap<>();
        this.typeMap = new HashMap<>();
    }

    /**
     * 注册数据类型，用于泛型反序列化
     * @param key 数据键
     * @param type 数据类型Class
     */
    public void registerType(String key, Class<?> type) {
        typeMap.put(key, type);
    }

    @Override
    public boolean save(DataRecord<?> record) {
        if (record == null || record.getKey() == null) {
            return false;
        }

        try {
            UUID key = record.getKey();
            File file = getOrCreateFile(key);
            FileType fileType = FileType.JSON;

            // 将记录序列化为字符串
            String content = serializeRecord(record);
            if (content == null) {
                return false;
            }

            // 将内容保存到文件
            ByteArrayInputStream inputStream = new ByteArrayInputStream(
                    content.getBytes(StandardCharsets.UTF_8));

            ObjectFileInfo fileInfo = createFileInfo(key, content.length(), fileType);
            objectStorage.saveFile(fileInfo, inputStream);

            return true;
        } catch (Exception e) {
            Log.e(TAG, "保存数据记录失败: " + e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int saveAll(List<DataRecord> records) {
        if (records == null || records.isEmpty()) {
            return 0;
        }

        int successCount = 0;
        for (DataRecord record : records) {
            if (save(record)) {
                successCount++;
            }
        }
        return successCount;
    }

    @Override
    public Optional<DataRecord> findByKey(UUID key) {
        if (key == null || !exists(key)) {
            return Optional.empty();
        }

        try {
            UUID fileId = key;
            ObjectFileInfo fileInfo = objectStorage.getFileInfo(fileId)
                    .orElseThrow(() -> new ObjectStorageException("文件信息不存在"));
            
            InputStream inputStream = objectStorage.loadFile(fileId);
            
            // 反序列化记录
            DataRecord<?> record = deserializeRecord(key, inputStream);
            return Optional.ofNullable(record);
        } catch (Exception e) {
            Log.e(TAG, "查找数据记录失败: " + e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<DataRecord> findAll() {
        File dataDir = FileStorageConfig.getDataDirectory();
        File[] files = dataDir.listFiles(file ->
                file.isFile() && file.getName().endsWith(".json"));

        if (files == null || files.length == 0) {
            return new ArrayList<>();
        }

        List<DataRecord> result = new ArrayList<>();
        for (File file : files) {
            String fileName = file.getName();
            String keyStr = fileName.substring(0, fileName.lastIndexOf('.'));
            try {
                UUID key = UUID.fromString(keyStr);
                findByKey(key).ifPresent(result::add);
            } catch (IllegalArgumentException e) {
                Log.e(TAG, "无效的UUID格式: " + keyStr, e);
            }
        }
        return result;
    }

    @Override
    public List<DataRecord> findByQuery(String query) {
        // 简单实现：过滤所有记录，检查内容是否包含查询字符串
        return findAll().stream()
                .filter(record -> record.toString().contains(query))
                .collect(Collectors.toList());
    }

    @Override
    public boolean update(DataRecord record) {
        if (record == null || record.getKey() == null) {
            return false;
        }

        UUID key = record.getKey();
        if (!exists(key)) {
            return false;
        }

        // 删除现有记录，然后保存新记录
        delete(key);
        return save(record);
    }

    @Override
    public boolean delete(UUID key) {
        if (key == null || !exists(key)) {
            return false;
        }

        try {
            UUID fileId = key;
            boolean success = objectStorage.deleteFile(fileId);
            if (success) {
                fileMap.remove(key);
            }
            return success;
        } catch (Exception e) {
            Log.e(TAG, "删除数据记录失败: " + e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int deleteAll(List<UUID> keys) {
        if (keys == null || keys.isEmpty()) {
            return 0;
        }

        int successCount = 0;
        for (UUID key : keys) {
            if (delete(key)) {
                successCount++;
            }
        }
        return successCount;
    }

    @Override
    public boolean clear() {
        List<UUID> allKeys = new ArrayList<>(fileMap.keySet());
        int deletedCount = deleteAll(allKeys);
        return deletedCount == allKeys.size();
    }

    @Override
    public long count() {
        File dataDir = FileStorageConfig.getDataDirectory();
        File[] files = dataDir.listFiles(file -> 
                file.isFile() && file.getName().endsWith(".json"));
        return files != null ? files.length : 0;
    }

    @Override
    public boolean exists(UUID key) {
        if (key == null) {
            return false;
        }

        try {
            return objectStorage.fileExists(key);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取或创建文件
     * @param key 数据键
     * @return 文件对象
     */
    private File getOrCreateFile(UUID key) {
        UUID fileId;
        try {
            fileId = key;
        } catch (IllegalArgumentException e) {
            fileId = UUID.randomUUID();
        }
        
        File file = FileStorageConfig.getFileForId(fileId);
        fileMap.put(key, file);
        return file;
    }

    /**
     * 创建文件信息对象
     * @param key 数据键
     * @param size 文件大小
     * @param fileType 文件类型
     * @return 文件信息对象
     */
    private ObjectFileInfo createFileInfo(UUID key, long size, FileType fileType) {
        UUID fileId;
        try {
            fileId = key;
        } catch (IllegalArgumentException e) {
            fileId = UUID.randomUUID();
        }

        String fileName = key + ".json";

        return ObjectFileInfo.builder(
                fileId,
                fileName,
                size,
                fileType,
                Instant.now(),
                1)
                .build();
    }

    /**
     * 序列化数据记录
     * @param record 数据记录
     * @return 序列化后的JSON字符串
     */
    private <T> String serializeRecord(DataRecord<T> record) {
        try {
            return gson.toJson(record);
        } catch (Exception e) {
            Log.e(TAG, "序列化数据记录失败: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * 反序列化数据记录
     * @param key 数据键
     * @param inputStream 文件输入流
     * @return 反序列化后的数据记录
     */
    private DataRecord<?> deserializeRecord(UUID key, InputStream inputStream) {
        try {
            Class<?> contentType = typeMap.getOrDefault(key, Object.class);
            Type recordType = TypeToken.getParameterized(DataRecord.class, contentType).getType();

            Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
            return gson.fromJson(reader, recordType);
        } catch (Exception e) {
            Log.e(TAG, "反序列化数据记录失败: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Instant类型的JSON适配器
     */
    private static class InstantTypeAdapter implements com.google.gson.JsonSerializer<Instant>, 
                                                    com.google.gson.JsonDeserializer<Instant> {
        @Override
        public com.google.gson.JsonElement serialize(Instant src, Type typeOfSrc, 
                                                  com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }

        @Override
        public Instant deserialize(com.google.gson.JsonElement json, Type typeOfT, 
                                 com.google.gson.JsonDeserializationContext context) 
                                 throws com.google.gson.JsonParseException {
            return Instant.parse(json.getAsString());
        }
    }
}
