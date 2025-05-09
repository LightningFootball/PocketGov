package com.pocketgov.aiassitant.util;

import android.util.Log;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.repository.FileType;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.util.IdGenerator;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 工具类，用于初始化OpenAI API配置
 */
public class OpenAIConfigUtil {
    private static final String TAG = "OpenAIConfigUtil";
    
    // 为API配置文件生成基于名称的UUID
    private static final UUID OPENAI_CONFIG_UUID = IdGenerator.generateNameBasedUuid("openai_api_config");
    
    // 用于JSON序列化/反序列化的类型
    private static final Type CONFIG_MAP_TYPE = new TypeToken<Map<String, Object>>() {}.getType();
    
    // 是否强制重新初始化，不管配置是否已存在
    private static final boolean FORCE_REINITIALIZE = true;
    
    // OpenAI API配置
    public static final String DEFAULT_API_URL = "https://generativelanguage.googleapis.com/v1beta/openai/";
    public static final String DEFAULT_API_KEY = "AIzaSyDJiVrVEhbezIFzOHa2vM2YMs0NQ24qMJ0";
    public static final String DEFAULT_MODEL_ID = "gemini-2.0-flash";
    public static final int DEFAULT_MAX_TOKENS = 500;
    public static final double DEFAULT_TEMPERATURE = 0.7;
    
    // 私有构造函数防止实例化
    private OpenAIConfigUtil() {
        throw new IllegalStateException("工具类不应被实例化");
    }
    
    /**
     * 初始化OpenAI API配置
     * 如果配置不存在或者FORCE_REINITIALIZE为true，则写入默认配置
     * 
     * @param storageContract Storage合约实现
     * @return 初始化是否成功
     */
    public static boolean initializeOpenAIConfig(StorageContract storageContract) {
        // 检查是否需要强制重新初始化
        if (FORCE_REINITIALIZE) {
            Log.d(TAG, "强制重新初始化设置为true，直接进行配置写入，UUID: " + OPENAI_CONFIG_UUID);
        } else {
            // 尝试读取现有配置
            StorageRequest<Map<String, Object>> readRequest = new StorageRequest.Builder<Map<String, Object>>()
                    .operationType(OperationType.READ)
                    .storageType(StorageType.STRUCTURED)
                    .uuid(OPENAI_CONFIG_UUID)
                    .classType(CONFIG_MAP_TYPE)
                    .build();
                    
            try {
                StorageResponse<Map<String, Object>> readResponse = storageContract.executeRequest(readRequest);
                // 如果配置已存在且包含所有必要字段，则不需要初始化
                if (readResponse.isSuccess() && readResponse.getData() != null && isValidConfig(readResponse.getData())) {
                    Log.d(TAG, "OpenAI API配置已存在，UUID: " + OPENAI_CONFIG_UUID + "。跳过初始化。");
                    return true;
                } else if (readResponse.isSuccess() && readResponse.getData() != null) {
                    // 配置存在但不完整，进行重写
                    Log.d(TAG, "OpenAI API配置存在但不完整，UUID: " + OPENAI_CONFIG_UUID + "。进行初始化。");
                } else {
                    // 配置不存在，进行写入
                    Log.d(TAG, "未找到OpenAI API配置，UUID: " + OPENAI_CONFIG_UUID + "。进行初始化。");
                }
            } catch (Exception e) {
                Log.e(TAG, "检查OpenAI API配置时出错，UUID: " + OPENAI_CONFIG_UUID + "。进行初始化。错误: " + e.getMessage());
            }
        }
        
        // 生成并写入默认配置
        Log.d(TAG, "初始化/覆盖OpenAI API配置，UUID: " + OPENAI_CONFIG_UUID);
        Map<String, Object> defaultConfig = createDefaultConfig();
        
        StorageRequest<Map<String, Object>> writeRequest = new StorageRequest.Builder<Map<String, Object>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(OPENAI_CONFIG_UUID)
                .data(defaultConfig)
                .structuredWriteType(FileType.JSON)
                .build();
                
        try {
            StorageResponse<Map<String, Object>> writeResponse = storageContract.executeRequest(writeRequest);
            if (!writeResponse.isSuccess()) {
                Log.e(TAG, "初始化OpenAI API配置失败: " + writeResponse.getMessage());
            } else {
                Log.d(TAG, "成功写入OpenAI API配置，UUID: " + OPENAI_CONFIG_UUID);
            }
            return writeResponse.isSuccess();
        } catch (Exception e) {
            Log.e(TAG, "初始化OpenAI API配置写入时出错，UUID: " + OPENAI_CONFIG_UUID);
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 检查配置是否包含所有必要字段
     * 
     * @param config 配置Map
     * @return 配置是否有效
     */
    private static boolean isValidConfig(Map<String, Object> config) {
        return config.containsKey("apiUrl") && 
               config.containsKey("apiKey") && 
               config.containsKey("modelId") && 
               config.containsKey("maxTokens") && 
               config.containsKey("temperature");
    }
    
    /**
     * 创建默认配置Map
     * 
     * @return 包含默认配置的Map
     */
    private static Map<String, Object> createDefaultConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("apiUrl", DEFAULT_API_URL);
        config.put("apiKey", DEFAULT_API_KEY);
        config.put("modelId", DEFAULT_MODEL_ID);
        config.put("maxTokens", DEFAULT_MAX_TOKENS);
        config.put("temperature", DEFAULT_TEMPERATURE);
        return config;
    }
    
    /**
     * 读取OpenAI API配置
     * 
     * @param storageContract Storage合约实现
     * @return 配置Map，如果读取失败则返回默认配置
     */
    public static Map<String, Object> readOpenAIConfig(StorageContract storageContract) {
        StorageRequest<Map<String, Object>> readRequest = new StorageRequest.Builder<Map<String, Object>>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(OPENAI_CONFIG_UUID)
                .classType(CONFIG_MAP_TYPE)
                .build();
                
        try {
            StorageResponse<Map<String, Object>> readResponse = storageContract.executeRequest(readRequest);
            if (readResponse.isSuccess() && readResponse.getData() != null) {
                return readResponse.getData();
            }
        } catch (Exception e) {
            Log.e(TAG, "读取OpenAI API配置时出错: " + e.getMessage());
        }
        
        // 如果读取失败，返回默认配置
        return createDefaultConfig();
    }
} 