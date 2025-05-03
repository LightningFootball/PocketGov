package com.pocketgov.repository.datastructured.file;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.pocketgov.repository.FileType;
import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.local.LocalStorageConfig;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.repository.objectstorage.minio.MinioStorageRepository;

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
 */
public class FileDataStorageRepository implements DataStorageRepository {
    private static final String TAG = "FileDataStorageRepo";

    // 控制使用哪个对象存储库的常量 (true: MinIO, false: Local)
    private static final boolean USE_MINIO_STORAGE = true;

    private final Context context;
    private final Gson gson;
    private final ObjectStorageRepository objectStorage;

    public FileDataStorageRepository() {
        try {
            // 检查文件存储配置是否已初始化
            FileStorageConfig.getDataDirectory();
            // 确保本地存储配置已初始化 (LocalStorageRepository 需要)
            LocalStorageConfig.getBaseDirectory();
            // 如果使用 MinIO，确保 MinIO 配置已初始化
            if (USE_MINIO_STORAGE) {
                MinioConfig.getEndpoint(); // 调用一个需要初始化的方法来触发检查
            }
        } catch (IllegalStateException e) {
            throw new IllegalStateException("使用 FileDataStorageRepository 前必须先初始化相关存储配置 (FileStorageConfig, LocalStorageConfig, MinioConfig)", e);
        }

        // 初始化GSON序列化工具
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Instant.class, new InstantTypeAdapter())
                .registerTypeAdapter(UUID.class, new UUIDTypeAdapter())
                .setPrettyPrinting()
                .create();

        // 获取应用上下文
        this.context = FileStorageConfig.getContext();

        // 根据常量选择初始化对象存储
        if (USE_MINIO_STORAGE) {
            this.objectStorage = new MinioStorageRepository();
            Log.i(TAG, "Using MinioStorageRepository");
        } else {
            this.objectStorage = new LocalStorageRepository();
            Log.i(TAG, "Using LocalStorageRepository");
        }
    }

    @Override
    public <T> boolean write(UUID uuid, T data) {
        if (data == null) {
            throw new IllegalArgumentException("数据不能为空");
        }

        // 将数据转换为JSON字符串
        String jsonData = gson.toJson(data);

        // 创建文件路径
        String filePath = FileStorageConfig.getDataDirectory() + File.separator + uuid.toString() + ".json";

        // 创建文件对象
        File file = new File(filePath);

        try {
            // 将JSON字符串写入文件
            ObjectFileInfo fileInfo = ObjectFileInfo.builder(
                    uuid,
                    file.getName(),
                    jsonData.getBytes(StandardCharsets.UTF_8).length,
                    FileType.JSON,
                    Instant.now(),
                    1)
                    .withModifiedTime(Instant.now())
                    .build();
            objectStorage.saveFile(fileInfo, new ByteArrayInputStream(jsonData.getBytes(StandardCharsets.UTF_8)));
            return true;
        } catch (ObjectStorageException e) {
            Log.e(TAG, "写入数据失败", e);
            return false;
        }
    }

    @Override
    public <T> T read(UUID uuid, Type type) {
        // 创建文件路径
        String filePath = FileStorageConfig.getDataDirectory() + File.separator + uuid.toString() + ".json";

        try {
            // 从对象存储中读取文件
            InputStream inputStream = objectStorage.loadFile(uuid);
            if (inputStream == null) {
                Log.e(TAG, "无法读取文件: " + filePath);
                return null;
            }

            // 使用Reader来读取JSON数据
            Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            // 将JSON反序列化为指定类型的对象
            T data = gson.fromJson(reader, type);

            // 关闭输入流
            inputStream.close();

            return data;
        } catch (ObjectStorageException e) {
            Log.e(TAG, "读取文件时出错: " + filePath, e);
            return null;
        } catch (JsonSyntaxException e) {
            Log.e(TAG, "JSON解析错误: " + filePath, e);
            return null;
        } catch (JsonIOException e) {
            Log.e(TAG, "JSON读取IO错误: " + filePath, e);
            return null;
        } catch (Exception e) {
            Log.e(TAG, "读取数据时发生未知错误: " + filePath, e);
            return null;
        }
    }
    @Override
    public boolean delete(UUID uuid) {
        // 创建文件路径
        String filePath = FileStorageConfig.getDataDirectory() + File.separator + uuid.toString() + ".json";

        // 创建文件对象
        File file = new File(filePath);

        try {
            // 删除文件
            return objectStorage.deleteFile(uuid);
        } catch (ObjectStorageException e) {
            Log.e(TAG, "删除数据失败", e);
            return false;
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

    /**
     * UUID类型的JSON适配器
     */
    private static class UUIDTypeAdapter implements com.google.gson.JsonSerializer<UUID>,
            com.google.gson.JsonDeserializer<UUID> {
        @Override
        public com.google.gson.JsonElement serialize(UUID src, Type typeOfSrc,
                                                     com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }

        @Override
        public UUID deserialize(com.google.gson.JsonElement json, Type typeOfT,
                                com.google.gson.JsonDeserializationContext context)
                throws com.google.gson.JsonParseException {
            return UUID.fromString(json.getAsString());
        }
    }
}
