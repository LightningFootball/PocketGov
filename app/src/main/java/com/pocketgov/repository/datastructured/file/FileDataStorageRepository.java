package com.pocketgov.repository.datastructured.file;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import com.pocketgov.repository.FileType;
import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.local.LocalStorageConfig;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.repository.objectstorage.minio.MinioStorageRepository;

// Simple XML imports
import org.simpleframework.xml.Serializer;
import org.simpleframework.xml.core.Persister;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

/**
 * 文件存储实现，支持 JSON 和 XML 格式
 */
public class FileDataStorageRepository implements DataStorageRepository {
    private static final String TAG = "FileDataStorageRepo";

    // 控制使用哪个对象存储库的常量 (true: MinIO, false: Local)
    private static final boolean USE_MINIO_STORAGE = true;
    // 控制使用哪种数据格式的常量 (true: XML, false: JSON - 默认)
    private static final boolean USE_XML_FORMAT = false;

    private final Context context;
    private final Gson gson;
    private final Serializer xmlSerializer; // Simple XML Serializer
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
                .registerTypeAdapter(Instant.class, new InstantTypeAdapter()) // 保留 Gson 的 Instant/UUID 适配器，以防万一
                .registerTypeAdapter(UUID.class, new UUIDTypeAdapter())
                .setPrettyPrinting()
                .create();

        // 初始化 Simple XML Serializer
        this.xmlSerializer = new Persister();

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

        String fileExtension = USE_XML_FORMAT ? ".xml" : ".json";
        FileType fileType = USE_XML_FORMAT ? FileType.XML : FileType.JSON;
        String filePath = FileStorageConfig.getDataDirectory() + File.separator + uuid.toString() + fileExtension;
        File file = new File(filePath); // 主要用于获取文件名

        try {
            byte[] dataBytes;
            if (USE_XML_FORMAT) {
                // 使用 Simple XML 序列化
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                Writer writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
                xmlSerializer.write(data, writer);
                dataBytes = baos.toByteArray();
                Log.d(TAG, "Serializing data to XML for UUID: " + uuid);
            } else {
                // 使用 Gson 序列化
                String jsonData = gson.toJson(data);
                dataBytes = jsonData.getBytes(StandardCharsets.UTF_8);
                Log.d(TAG, "Serializing data to JSON for UUID: " + uuid);
            }

            ObjectFileInfo fileInfo = ObjectFileInfo.builder(
                    uuid,
                    file.getName(), // 使用带扩展名的文件名
                    dataBytes.length,
                    fileType,
                    Instant.now(),
                    1) // 初始版本为 1
                    .withModifiedTime(Instant.now())
                    .build();

            objectStorage.saveFile(fileInfo, new ByteArrayInputStream(dataBytes));
            Log.i(TAG, "Successfully wrote data for UUID: " + uuid + " as " + fileExtension);
            return true;
        } catch (ObjectStorageException e) {
            Log.e(TAG, "写入数据失败 (ObjectStorage): " + uuid, e);
            return false;
        } catch (Exception e) { // 捕获 Simple XML 可能抛出的异常
            Log.e(TAG, "写入数据失败 (Serialization): " + uuid, e);
            return false;
        }
    }

    @Override
    public <T> T read(UUID uuid, Type type) {
        // 注意：SimpleXML 通常需要 Class<T> 而不是 Type。这里做了简化处理。
        // 如果 type 是 ParameterizedType，SimpleXML 可能无法直接处理。
        if (!(type instanceof Class<?>)) {
            Log.w(TAG, "Reading generic types with SimpleXML might not work as expected. Type: " + type);
            // 对于泛型，可能需要回退到 JSON 或寻找其他 XML 解决方案
            if (!USE_XML_FORMAT) {
                 Log.d(TAG, "Attempting to read generic type with Gson.");
            } else {
                 Log.e(TAG, "Cannot reliably read generic type " + type + " using SimpleXML.");
                 return null; // 或者抛出异常
            }
        }

        String fileExtension = USE_XML_FORMAT ? ".xml" : ".json";
        String filePath = FileStorageConfig.getDataDirectory() + File.separator + uuid.toString() + fileExtension;
        Log.d(TAG, "Attempting to read data for UUID: " + uuid + " from " + filePath);

        try (InputStream inputStream = objectStorage.loadFile(uuid)) {
            if (inputStream == null) {
                // loadFile 内部应该已经记录了错误，这里可以不再重复记录
                // Log.e(TAG, "无法读取文件，InputStream 为 null: " + filePath);
                return null;
            }

            T data;
            if (USE_XML_FORMAT) {
                // 使用 Simple XML 反序列化
                // 需要将 Type 转换为 Class。这对于非泛型类型通常有效。
                @SuppressWarnings("unchecked")
                Class<T> clazz = (Class<T>) type;
                data = xmlSerializer.read(clazz, inputStream);
                Log.d(TAG, "Successfully deserialized XML data for UUID: " + uuid);
            } else {
                // 使用 Gson 反序列化
                Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                data = gson.fromJson(reader, type);
                Log.d(TAG, "Successfully deserialized JSON data for UUID: " + uuid);
            }
            return data;

        } catch (ObjectStorageException e) {
            // 文件不存在等 ObjectStorageException 通常在 loadFile 中处理并可能返回 null 或抛出
            // 这里主要捕获 getFileForId 等可能产生的异常，或记录特定的读取错误
            Log.e(TAG, "读取文件时出错 (ObjectStorage): " + filePath, e);
            return null;
        } catch (JsonSyntaxException | JsonIOException e) { // Gson 异常
            Log.e(TAG, "JSON 处理错误: " + filePath, e);
            return null;
        } catch (Exception e) { // 捕获 Simple XML 或其他未知异常
            Log.e(TAG, "读取数据时发生错误 (Deserialization/IO): " + filePath, e);
            return null;
        }
    }

    @Override
    public boolean delete(UUID uuid) {
        // 尝试同时删除两种可能的文件，因为我们不知道之前是用哪种格式保存的
        // 或者，如果确定全局切换，只删除当前配置的格式
        // 这里采用更健壮的方式：尝试删除两种格式

        boolean deletedJson = false;
        boolean deletedXml = false;
        boolean errorOccurred = false;

        // 尝试删除 JSON 文件
        String jsonFilePath = FileStorageConfig.getDataDirectory() + File.separator + uuid.toString() + ".json";
        try {
            // 检查文件是否存在再删除，避免不必要的异常日志
            if (objectStorage.fileExists(uuid)) { // 假设 fileExists 检查的是对象本身，不关心扩展名
                 // 或者需要一个更具体的检查方法，如 getFileInfo 来判断类型
                 // 简化处理：直接尝试删除，忽略文件不存在的错误
                 deletedJson = objectStorage.deleteFile(uuid); // 假设 deleteFile 内部处理了文件不存在的情况
                 Log.d(TAG, "Attempted to delete JSON for UUID: " + uuid + " Result: " + deletedJson);
            }
        } catch (ObjectStorageException e) {
             // 忽略文件不存在的特定错误，记录其他错误
             if (!e.getMessage().contains("不存在")) { // 简单的错误消息检查
                 Log.w(TAG, "删除 JSON 文件时出错 (可能文件不存在或权限问题): " + jsonFilePath, e);
                 errorOccurred = true;
             }
        }

        // 尝试删除 XML 文件 (使用相同的 UUID，因为对象存储是基于 UUID 的)
        String xmlFilePath = FileStorageConfig.getDataDirectory() + File.separator + uuid.toString() + ".xml";
        try {
            // 再次尝试删除，即使上面可能已经删除了对象
            if (objectStorage.fileExists(uuid)) { // 再次检查，以防万一
                deletedXml = objectStorage.deleteFile(uuid);
                Log.d(TAG, "Attempted to delete XML for UUID: " + uuid + " Result: " + deletedXml);
            }
        } catch (ObjectStorageException e) {
            if (!e.getMessage().contains("不存在")) {
                Log.w(TAG, "删除 XML 文件时出错 (可能文件不存在或权限问题): " + xmlFilePath, e);
                errorOccurred = true;
            }
        }

        // 如果至少有一个删除成功，或者两个都不存在，则认为操作成功
        // 如果在尝试删除过程中发生了非“文件不存在”的错误，则报告失败
        return (deletedJson || deletedXml) && !errorOccurred;
    }

    // --- Gson Type Adapters (保持不变) ---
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
