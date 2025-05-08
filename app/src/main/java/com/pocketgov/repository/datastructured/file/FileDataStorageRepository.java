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
import com.pocketgov.repository.datastructured.util.InstantTransform;
import com.pocketgov.repository.datastructured.util.UUIDTransform;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.local.LocalStorageConfig;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.repository.objectstorage.minio.MinioStorageRepository;

// Simple XML imports
import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;
import org.simpleframework.xml.Serializer;
import org.simpleframework.xml.convert.RegistryStrategy;
import org.simpleframework.xml.core.Persister;
import org.simpleframework.xml.strategy.Strategy;
import org.simpleframework.xml.strategy.TreeStrategy;
import org.simpleframework.xml.strategy.Value;
import org.simpleframework.xml.stream.InputNode;
import org.simpleframework.xml.stream.OutputNode;
import org.simpleframework.xml.transform.Matcher;
import org.simpleframework.xml.transform.Transform;
import org.simpleframework.xml.transform.RegistryMatcher;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.pocketgov.repository.datastructured.util.UserIdentityTransform;
import com.pocketgov.authentication.model.UserIdentity;

/**
 * 文件存储实现，支持 JSON 和 XML 格式
 */
public class FileDataStorageRepository implements DataStorageRepository {
    private static final String TAG = "FileDataStorageRepo";

    // 控制使用哪个对象存储库的常量 (true: MinIO, false: Local)
    private static final boolean USE_MINIO_STORAGE = true;

    private final Context context;
    private final Gson gson;
    private final Serializer xmlSerializer; // Simple XML Serializer
    private final ObjectStorageRepository objectStorage;
    
    /**
     * ArrayList的XML包装类，用于解决SimpleXML无法直接序列化ArrayList的问题
     * @param <T> 列表元素类型
     */
    @Root(name = "list")
    public static class ArrayListWrapper<T> {
        @ElementList(inline = true, entry = "item", required = false)
        private ArrayList<T> items;  // 不使用final，让SimpleXML可以修改

        public ArrayListWrapper() {
            this.items = new ArrayList<>();
        }

        public ArrayListWrapper(ArrayList<T> items) {
            this.items = items != null ? items : new ArrayList<>();
        }

        public ArrayList<T> getItems() {
            return items;
        }
        
        public void setItems(ArrayList<T> items) {
            this.items = items != null ? items : new ArrayList<>();
        }
    }

    /**
     * 特定类型的List包装类，用于处理需要特殊处理的元素类型
     * @param <T> 元素类型
     */
    @Root(name = "list")
    public static class TypedListWrapper<T> {
        private final Class<T> type;
        
        @ElementList(inline = true, entry = "item", required = false)
        private ArrayList<T> items;
        
        public TypedListWrapper(Class<T> type) {
            this.type = type;
            this.items = new ArrayList<>();
        }
        
        public TypedListWrapper(Class<T> type, ArrayList<T> items) {
            this.type = type;
            this.items = items != null ? items : new ArrayList<>();
        }
        
        public ArrayList<T> getItems() {
            return items;
        }
        
        public void setItems(ArrayList<T> items) {
            this.items = items != null ? items : new ArrayList<>();
        }
        
        public Class<T> getType() {
            return type;
        }
    }

    /**
     * XML预处理器，在反序列化前进行一些预处理操作
     */
    private static class XmlPreprocessor {
        /**
         * 尝试识别和修复XML内容中的问题
         * @param xmlContent XML内容
         * @return 修复后的XML内容
         */
        public static String preprocess(String xmlContent) {
            // 如果检测到Credential相关的标签但没有适当的根元素，尝试添加
            if (xmlContent.contains("<Credential>") && !xmlContent.contains("<Root>")) {
                return wrapWithRoot(xmlContent);
            }
            return xmlContent;
        }
        
        /**
         * 用Root标签包装XML内容
         */
        private static String wrapWithRoot(String xmlContent) {
            return "<Root>" + xmlContent + "</Root>";
        }
    }

    /**
     * 专门处理User和Credential类型的反序列化
     */
    @SuppressWarnings("unchecked")
    private <T> T deserializeSpecialTypes(byte[] xmlBytes, java.lang.reflect.Type type) {
        try {
            // 将XML转换为文本
            String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
            
            // 预处理XML内容
            xmlContent = XmlPreprocessor.preprocess(xmlContent);
            
            // 检查是否是特殊类型的列表
            if (type instanceof ParameterizedType) {
                ParameterizedType paramType = (ParameterizedType) type;
                java.lang.reflect.Type rawType = paramType.getRawType();
                
                // 如果是List或ArrayList，获取元素类型
                if ((rawType.equals(List.class) || rawType.equals(ArrayList.class)) 
                        && paramType.getActualTypeArguments().length > 0) {
                    java.lang.reflect.Type elemType = paramType.getActualTypeArguments()[0];
                    String typeName = elemType.toString();
                    
                    // 检查元素类型
                    if (typeName.contains("Credential")) {
                        // 将XML转换为JSON，此处可根据实际需要扩展
                        try {
                            Log.d(TAG, "尝试使用JSON处理Credential列表");
                            return safeFromJson(xmlContent, type);
                        } catch (Exception e) {
                            Log.w(TAG, "JSON处理Credential列表失败: " + e.getMessage());
                        }
                    }
                }
            }
            
            // 默认返回null，表示无法用特殊方式处理
            return null;
        } catch (Exception e) {
            Log.e(TAG, "特殊类型反序列化失败: " + e.getMessage(), e);
            return null;
        }
    }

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
                .registerTypeAdapter(Instant.class, new InstantTypeAdapter()) // JSON适配器
                .registerTypeAdapter(UUID.class, new UUIDTypeAdapter())
                .setPrettyPrinting()
                .create();

        try {
            // 初始化 Simple XML Serializer，添加自定义转换器
            RegistryMatcher matcher = new RegistryMatcher();
            matcher.bind(UUID.class, UUIDTransform.class);
            matcher.bind(Instant.class, InstantTransform.class);
            matcher.bind(UserIdentity.class, UserIdentityTransform.class); // 注册UserIdentity转换器
            
            // 使用TreeStrategy替代默认策略，更好地处理复杂类型
            Strategy strategy = new TreeStrategy();
            this.xmlSerializer = new Persister(strategy, matcher);
            
            Log.i(TAG, "SimpleXML Serializer初始化成功，已注册UUID、Instant和UserIdentity转换器，使用TreeStrategy策略");
        } catch (Exception e) {
            Log.e(TAG, "SimpleXML Serializer初始化失败", e);
            throw new RuntimeException("SimpleXML初始化失败", e);
        }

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
        return write(uuid, data, FileType.JSON); // 默认使用JSON格式
    }

    /**
     * 将数据写入存储，并指定使用的数据格式
     * 
     * @param uuid 数据唯一标识
     * @param data 要存储的数据
     * @param fileType 存储格式（FileType.JSON 或 FileType.XML）
     * @return 操作是否成功
     */
    public <T> boolean write(UUID uuid, T data, FileType fileType) {
        if (data == null) {
            throw new IllegalArgumentException("数据不能为空");
        }
        
        if (fileType != FileType.JSON && fileType != FileType.XML) {
            throw new IllegalArgumentException("结构化数据只支持 JSON 或 XML 格式");
        }

        boolean isXml = (fileType == FileType.XML);
        
        // XML序列化前检查
        if (isXml && !isXmlSerializable(data)) {
            Log.w(TAG, "检测到对象可能无法使用SimpleXML序列化，自动切换为JSON格式");
            isXml = false;
            fileType = FileType.JSON;
        }
        
        String fileExtension = isXml ? ".xml" : ".json";
        String filePath = FileStorageConfig.getDataDirectory() + File.separator + uuid.toString() + fileExtension;
        File file = new File(filePath); // 主要用于获取文件名

        ByteArrayOutputStream baos = null;
        Writer writer = null;
        
        try {
            byte[] dataBytes;
            baos = new ByteArrayOutputStream();
            
            if (isXml) {
                // 使用 Simple XML 序列化
                writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
                
                if (data instanceof ArrayList) {
                    try {
                        // 将ArrayList包装后再序列化
                        ArrayListWrapper<?> wrapper = new ArrayListWrapper<>((ArrayList<?>) data);
                        xmlSerializer.write(wrapper, writer);
                        Log.d(TAG, "成功将ArrayList序列化为XML，UUID: " + uuid);
                    } catch (Exception e) {
                        Log.e(TAG, "ArrayList XML序列化失败: " + e.getMessage(), e);
                        throw e;
                    }
                } else {
                    try {
                        // 其他类型直接序列化
                        xmlSerializer.write(data, writer);
                        Log.d(TAG, "成功将数据序列化为XML，UUID: " + uuid);
                    } catch (Exception e) {
                        Log.e(TAG, "XML序列化失败，类型: " + data.getClass().getName() + ", 错误: " + e.getMessage(), e);
                        throw e;
                    }
                }
                
                writer.flush(); // 确保所有数据都写入
                dataBytes = baos.toByteArray();
            } else {
                // 使用 Gson 序列化
                try {
                    // 使用安全的方式序列化数据
                    String jsonData;
                    if (data instanceof ArrayList) {
                        // 对ArrayList等集合类型特殊处理
                        if (((ArrayList<?>) data).isEmpty()) {
                            jsonData = "[]"; // 空数组
                        } else {
                            // 针对ArrayList，使用类型标记
                            jsonData = gson.toJson(data);
                        }
                    } else {
                        // 普通对象序列化
                        jsonData = gson.toJson(data); 
                    }
                    dataBytes = jsonData.getBytes(StandardCharsets.UTF_8);
                    Log.d(TAG, "成功将数据序列化为JSON，UUID: " + uuid);
                } catch (Exception e) {
                    Log.e(TAG, "JSON序列化失败，类型: " + data.getClass().getName() + ", 错误: " + e.getMessage(), e);
                    throw e;
                }
            }

            ObjectFileInfo fileInfo = ObjectFileInfo.builder(
                    uuid,
                    file.getName(), // 使用带扩展名的文件名
                    dataBytes.length,
                    fileType, // 使用传入的文件类型
                    Instant.now(),
                    1) // 初始版本为 1
                    .withModifiedTime(Instant.now())
                    .build();

            objectStorage.saveFile(fileInfo, new ByteArrayInputStream(dataBytes));
            Log.i(TAG, "数据写入成功，UUID: " + uuid + "，格式: " + fileExtension);
            return true;
        } catch (ObjectStorageException e) {
            Log.e(TAG, "写入数据失败 (对象存储异常): " + uuid, e);
            return false;
        } catch (Exception e) {
            Log.e(TAG, "写入数据失败 (序列化异常): " + uuid, e);
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
                if (baos != null) {
                    baos.close();
                }
            } catch (Exception e) {
                Log.w(TAG, "关闭流失败", e);
            }
        }
    }

    @Override
    public <T> T read(UUID uuid, java.lang.reflect.Type type) {
        if (uuid == null) {
            Log.e(TAG, "读取失败: UUID为null");
            return null;
        }
        
        if (type == null) {
            Log.e(TAG, "读取失败: 类型为null");
            return null;
        }

        // 注意：SimpleXML通常需要Class<T>而不是Type
        if (!(type instanceof Class<?>) && type.toString().contains("ArrayList")) {
            Log.d(TAG, "检测到ArrayList类型，将使用特殊处理: " + type);
        } else if (!(type instanceof Class<?>)) {
            Log.w(TAG, "SimpleXML可能无法处理复杂泛型类型: " + type);
        }

        Log.d(TAG, "尝试读取数据，UUID: " + uuid);
        
        InputStream inputStream = null;
        Reader reader = null;
        
        try {
            // 先获取文件信息，判断文件类型
            Optional<ObjectFileInfo> fileInfoOpt = objectStorage.getFileInfo(uuid);
            if (!fileInfoOpt.isPresent()) {
                Log.e(TAG, "无法获取文件信息: " + uuid);
                return null;
            }
            
            ObjectFileInfo fileInfo = fileInfoOpt.get();
            FileType fileType = fileInfo.getFileType();
            
            // 判断是否是有效的结构化数据类型
            boolean isXml = (fileType == FileType.XML);
            boolean isJson = (fileType == FileType.JSON);
            
            if (!isXml && !isJson) {
                Log.e(TAG, "不支持的文件类型: " + fileType + " 对于 UUID: " + uuid);
                return null;
            }
            
            inputStream = objectStorage.loadFile(uuid);
            if (inputStream == null) {
                Log.e(TAG, "无法读取文件内容: " + uuid);
                return null;
            }

            // 检查是否请求的是List<User>或List<Credential>类型
            boolean isCredentialList = false;
            boolean isUserList = false;
            
            if (type instanceof ParameterizedType) {
                ParameterizedType paramType = (ParameterizedType) type;
                java.lang.reflect.Type rawType = paramType.getRawType();
                
                if ((rawType.equals(List.class) || rawType.equals(ArrayList.class)) 
                        && paramType.getActualTypeArguments().length > 0) {
                    java.lang.reflect.Type elemType = paramType.getActualTypeArguments()[0];
                    String typeName = elemType.toString();
                    isCredentialList = typeName.contains("Credential");
                    isUserList = typeName.contains("User");
                    
                    Log.d(TAG, "检测到列表类型: " + typeName);
                }
            }

            T data;
            // 如果是XML格式且要读取的是Credential列表，尝试先转换为JSON再处理
            if (isXml && isCredentialList) {
                Log.w(TAG, "检测到读取Credential列表的XML文件，尝试先转换为JSON格式处理");
                // 读取整个XML内容
                byte[] xmlBytes = readAllBytes(inputStream);
                
                try {
                    // 尝试使用JSON处理
                    String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
                    // 这里可能需要从XML到JSON的转换逻辑，暂时使用JSON反序列化
                    data = gson.fromJson(xmlContent, type);
                    Log.d(TAG, "成功通过JSON方式反序列化Credential列表，UUID: " + uuid);
                    return data;
                } catch (Exception e) {
                    Log.w(TAG, "使用JSON处理XML中的Credential列表失败，尝试标准XML处理: " + e.getMessage());
                    inputStream = new ByteArrayInputStream(xmlBytes);
                }
            }
            
            if (isXml) {
                try {
                    // 将inputStream转换为字节数组，以便可能需要多次读取
                    byte[] xmlBytes = readAllBytes(inputStream);
                    
                    // 使用 Simple XML 反序列化
                    if (type instanceof Class<?>) {
                        // 对于普通类，直接反序列化
                        @SuppressWarnings("unchecked")
                        Class<T> clazz = (Class<T>) type;
                        data = xmlSerializer.read(clazz, new ByteArrayInputStream(xmlBytes));
                        Log.d(TAG, "成功从XML反序列化数据，UUID: " + uuid);
                    } else if (type instanceof ParameterizedType) {
                        // 处理泛型类型
                        ParameterizedType paramType = (ParameterizedType) type;
                        java.lang.reflect.Type rawType = paramType.getRawType();
                        
                        // 检查是否是List或ArrayList
                        if (rawType.equals(List.class) || rawType.equals(ArrayList.class)) {
                            try {
                                // 使用辅助方法处理List类型
                                data = (T) deserializeList(new ByteArrayInputStream(xmlBytes), paramType);
                                Log.d(TAG, "成功从XML反序列化泛型List，UUID: " + uuid);
                            } catch (Exception e) {
                                // 尝试解析错误信息，检查是否是Credential相关错误
                                if (e.getMessage() != null && e.getMessage().contains("Credential")) {
                                    Log.w(TAG, "检测到Credential反序列化错误，尝试转换策略");
                                    // 尝试使用JSON格式
                                    String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
                                    try {
                                        data = safeFromJson(xmlContent, type);
                                        if (data != null) {
                                            Log.d(TAG, "使用JSON方式成功反序列化，UUID: " + uuid);
                                            return data;
                                        }
                                    } catch (Exception jsonEx) {
                                        Log.e(TAG, "JSON转换尝试也失败: " + jsonEx.getMessage(), jsonEx);
                                    }
                                }
                                Log.e(TAG, "List反序列化失败: " + e.getMessage(), e);
                                throw e;
                            }
                        } else {
                            Log.e(TAG, "不支持的参数化泛型类型: " + type);
                            throw new UnsupportedOperationException("不支持的参数化泛型类型: " + type);
                        }
                    } else {
                        Log.e(TAG, "不支持的类型: " + type + " (" + type.getClass().getName() + ")");
                        throw new UnsupportedOperationException("不支持的类型: " + type);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "XML反序列化失败，类型: " + type + ", 错误: " + e.getMessage(), e);
                    throw e;
                }
            } else if (isJson) {
                try {
                    // 使用 Gson 反序列化
                    byte[] jsonBytes = readAllBytes(inputStream);
                    String jsonContent = new String(jsonBytes, StandardCharsets.UTF_8);
                    reader = new InputStreamReader(new ByteArrayInputStream(jsonBytes), StandardCharsets.UTF_8);
                    
                    // 使用安全的JSON反序列化
                    data = safeFromJson(jsonContent, type);
                    if (data != null) {
                        Log.d(TAG, "成功从JSON反序列化数据，UUID: " + uuid);
                    } else {
                        Log.w(TAG, "JSON反序列化返回null，UUID: " + uuid);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "JSON反序列化失败，类型: " + type + ", 错误: " + e.getMessage(), e);
                    throw e;
                }
            } else {
                throw new IllegalArgumentException("不支持的文件类型: " + fileType);
            }
            
            return data;

        } catch (ObjectStorageException e) {
            Log.e(TAG, "读取文件时出错 (对象存储异常): " + uuid, e);
            return null;
        } catch (JsonSyntaxException | JsonIOException e) {
            Log.e(TAG, "JSON处理错误: " + uuid, e);
            return null;
        } catch (Exception e) {
            Log.e(TAG, "读取数据时发生错误: " + uuid, e);
            e.printStackTrace();
            return null;
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (Exception e) {
                Log.w(TAG, "关闭流失败", e);
            }
        }
    }

    @Override
    public boolean delete(UUID uuid) {
        if (uuid == null) {
            Log.e(TAG, "删除失败: UUID为null");
            return false;
        }
        
        try {
            // 检查文件是否存在
            if (objectStorage.fileExists(uuid)) {
                // 执行删除
                boolean deleted = objectStorage.deleteFile(uuid);
                Log.d(TAG, "删除文件结果，UUID: " + uuid + "，结果: " + deleted);
                return deleted;
            } else {
                Log.w(TAG, "文件不存在，无法删除: " + uuid);
                return false;
            }
        } catch (ObjectStorageException e) {
            Log.e(TAG, "删除文件时出错: " + uuid, e);
            return false;
        }
    }

    // --- Gson Type Adapters ---
    /**
     * Instant类型的JSON适配器
     */
    private static class InstantTypeAdapter implements com.google.gson.JsonSerializer<Instant>,
                                                    com.google.gson.JsonDeserializer<Instant> {
        @Override
        public com.google.gson.JsonElement serialize(Instant src, java.lang.reflect.Type typeOfSrc,
                                                  com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }

        @Override
        public Instant deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type typeOfT,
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
        public com.google.gson.JsonElement serialize(UUID src, java.lang.reflect.Type typeOfSrc,
                                                     com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }

        @Override
        public UUID deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type typeOfT,
                                com.google.gson.JsonDeserializationContext context)
                throws com.google.gson.JsonParseException {
            return UUID.fromString(json.getAsString());
        }
    }

    // 添加一个辅助方法读取全部字节数据
    private byte[] readAllBytes(InputStream inputStream) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int bytesRead;
        byte[] data = new byte[4096]; // 4KB buffer
        
        while ((bytesRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, bytesRead);
        }
        
        buffer.flush();
        return buffer.toByteArray();
    }

    // 修改deserializeList方法，完善对不同类型泛型列表的支持
    @SuppressWarnings("unchecked")
    private <T, E> ArrayList<E> deserializeList(InputStream inputStream, ParameterizedType paramType) throws Exception {
        try {
            // 读取全部XML内容
            byte[] xmlBytes = readAllBytes(inputStream);
            
            // 获取元素类型
            java.lang.reflect.Type[] typeArguments = paramType.getActualTypeArguments();
            if (typeArguments.length == 0) {
                Log.w(TAG, "无法获取泛型参数类型");
                throw new IllegalArgumentException("无法获取List元素类型");
            }
            
            java.lang.reflect.Type elementType = typeArguments[0];
            String elemTypeName = elementType.toString();
            Log.d(TAG, "尝试反序列化类型: " + elemTypeName);
            
            // 检查是否需要特殊处理Credential类型
            if (elemTypeName.contains("Credential")) {
                Log.d(TAG, "检测到Credential类型，尝试使用JSON处理");
                String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
                ArrayList<E> jsonResult = (ArrayList<E>) safeFromJson(xmlContent, paramType);
                if (jsonResult != null) {
                    Log.d(TAG, "使用JSON成功处理Credential列表");
                    return jsonResult;
                }
            }
            
            // 从XML读取为通用ArrayList
            try {
                ArrayListWrapper<?> wrapper = xmlSerializer.read(ArrayListWrapper.class, new ByteArrayInputStream(xmlBytes));
                if (wrapper == null) {
                    Log.w(TAG, "XML反序列化失败: ArrayListWrapper为null");
                    return new ArrayList<>();
                }
                
                ArrayList<?> genericList = wrapper.getItems();
                
                // 如果列表为空，直接返回
                if (genericList == null || genericList.isEmpty()) {
                    Log.d(TAG, "反序列化的列表为空");
                    return new ArrayList<>();
                }
                
                // 获取元素类型和实际列表元素类型进行比较
                Object firstElement = genericList.get(0);
                
                if (firstElement != null) {
                    Log.d(TAG, "List元素类型: " + elementType + ", 实际元素类型: " + firstElement.getClass().getName());
                    
                    // 检查元素是否为预期类型
                    String expectedTypeName = elementType.toString();
                    if (expectedTypeName.contains(".")) {
                        expectedTypeName = expectedTypeName.substring(expectedTypeName.lastIndexOf('.') + 1);
                    }
                    if (expectedTypeName.contains("<")) {
                        expectedTypeName = expectedTypeName.substring(0, expectedTypeName.indexOf('<'));
                    }
                    
                    String actualTypeName = firstElement.getClass().getSimpleName();
                    if (!actualTypeName.equals(expectedTypeName)) {
                        Log.w(TAG, "警告：实际元素类型(" + actualTypeName + ")与预期类型(" + expectedTypeName + ")不匹配");
                    }
                } else {
                    Log.d(TAG, "List元素类型: " + elementType + ", 实际元素为null");
                }
                
                return (ArrayList<E>) genericList;
            } catch (Exception e) {
                Log.e(TAG, "SimpleXML反序列化列表失败: " + e.getMessage(), e);
                
                // 尝试读取XML内容
                String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
                Log.d(TAG, "XML内容预览: " + (xmlContent.length() > 100 ? xmlContent.substring(0, 100) + "..." : xmlContent));
                
                // 检查是否缺少根元素
                if (!xmlContent.trim().startsWith("<") || !xmlContent.contains("<list>")) {
                    Log.w(TAG, "尝试修复缺少根元素的XML");
                    xmlContent = "<list>" + xmlContent + "</list>";
                    xmlBytes = xmlContent.getBytes(StandardCharsets.UTF_8);
                    
                    try {
                        ArrayListWrapper<?> wrapper = xmlSerializer.read(ArrayListWrapper.class, new ByteArrayInputStream(xmlBytes));
                        if (wrapper != null) {
                            ArrayList<?> genericList = wrapper.getItems();
                            Log.d(TAG, "使用修复的XML成功反序列化");
                            return (ArrayList<E>) genericList;
                        }
                    } catch (Exception ex) {
                        Log.e(TAG, "修复XML后仍反序列化失败: " + ex.getMessage(), ex);
                    }
                }
                
                // 尝试使用JSON进行反序列化
                try {
                    ArrayList<E> result = (ArrayList<E>) safeFromJson(xmlContent, paramType);
                    if (result != null) {
                        Log.d(TAG, "使用JSON成功反序列化");
                        return result;
                    }
                } catch (Exception jsonEx) {
                    Log.e(TAG, "JSON反序列化也失败: " + jsonEx.getMessage(), jsonEx);
                }
                
                throw e;
            }
        } catch (Exception e) {
            Log.e(TAG, "deserializeList失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * 在写入XML数据前检查对象的可序列化性
     * @param data 要检查的对象
     * @return 如果对象可以被SimpleXML序列化则返回true
     */
    private boolean isXmlSerializable(Object data) {
        if (data == null) {
            return false;
        }
        
        // 检查是否是基本数据集合类型
        if (data instanceof ArrayList) {
            ArrayList<?> list = (ArrayList<?>) data;
            if (list.isEmpty()) {
                return true; // 空列表可以序列化
            }
            
            // 检查第一个元素是否可序列化
            Object firstItem = list.get(0);
            if (firstItem == null) {
                return true; // null元素可以序列化
            }
            
            return hasDefaultConstructor(firstItem.getClass());
        }
        
        // 检查类是否有无参构造函数
        Class<?> clazz = data.getClass();
        return hasDefaultConstructor(clazz);
    }
    
    /**
     * 检查类是否有无参构造函数
     */
    private boolean hasDefaultConstructor(Class<?> clazz) {
        try {
            // 尝试获取无参构造函数
            clazz.getDeclaredConstructor();
            return true;
        } catch (NoSuchMethodException e) {
            Log.w(TAG, "类 " + clazz.getName() + " 缺少无参构造函数，可能无法通过SimpleXML序列化");
            return false;
        }
    }

    // 使用Gson安全地反序列化JSON到泛型类型
    @SuppressWarnings("unchecked")
    private <T> T safeFromJson(String json, java.lang.reflect.Type type) {
        try {
            // 对于空JSON，直接处理
            if (json == null || json.trim().isEmpty() || json.equals("null")) {
                Log.w(TAG, "JSON为空，返回null");
                return null;
            }
            
            // 检查JSON是否为数组格式，但type不是集合类型
            boolean isJsonArray = json.trim().startsWith("[");
            boolean isCollectionType = false;
            
            if (type instanceof ParameterizedType) {
                ParameterizedType paramType = (ParameterizedType) type;
                java.lang.reflect.Type rawType = paramType.getRawType();
                isCollectionType = List.class.isAssignableFrom((Class<?>) rawType) || 
                                  ArrayList.class.isAssignableFrom((Class<?>) rawType);
            }
            
            // 如果JSON是数组但type不是集合类型，需要特殊处理
            if (isJsonArray && !isCollectionType) {
                Log.w(TAG, "JSON是数组但请求的类型不是集合: " + type);
                // 可以返回null或尝试转换第一个元素
                return null;
            }
            
            // 使用TypeToken处理泛型
            if (type instanceof ParameterizedType) {
                Log.d(TAG, "使用TypeToken处理泛型类型: " + type);
                return gson.fromJson(json, type);
            }
            
            // 普通类型
            return gson.fromJson(json, type);
        } catch (Exception e) {
            Log.e(TAG, "JSON反序列化失败: " + e.getMessage(), e);
            return null;
        }
    }
}
