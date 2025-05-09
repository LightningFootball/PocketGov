package com.pocketgov.aiassitant.model;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 用于管理HuggingFace API的配置
 * 使用SharedPreferences存储和检索运行时配置值
 */
public class HuggingFaceConfig {
    private static final String PREFS_NAME = "huggingface_config";
    
    // 配置键
    private static final String KEY_API_URL = "apiUrl";
    private static final String KEY_API_KEY = "apiKey";
    private static final String KEY_MODEL_ID = "modelId";
    private static final String KEY_MAX_LENGTH = "maxLength";
    private static final String KEY_TEMPERATURE = "temperature";
    
    // 默认值
    private static final String DEFAULT_API_URL = "https://api-inference.huggingface.co/models/";
    private static final String DEFAULT_API_KEY = ""; // 应该从安全存储中获取或需要用户输入
    private static final String DEFAULT_MODEL_ID = "gpt2";
    private static final int DEFAULT_MAX_LENGTH = 500;
    private static final double DEFAULT_TEMPERATURE = 0.7;
    
    private static SharedPreferences prefs;
    
    /**
     * 使用应用程序上下文初始化HuggingFaceConfig
     * 此方法应在应用程序启动时调用一次
     * 
     * @param context 应用程序上下文
     */
    public static void initialize(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * 获取API URL
     * 
     * @return API URL字符串
     */
    public static String getApiUrl() {
        validateInitialization();
        return prefs.getString(KEY_API_URL, DEFAULT_API_URL);
    }
    
    /**
     * 获取API密钥
     * 
     * @return API密钥字符串
     */
    public static String getApiKey() {
        validateInitialization();
        // 首先尝试从SharedPreferences获取API密钥
        String apiKey = prefs.getString(KEY_API_KEY, null);
        
        // 如果SharedPreferences中没有保存API密钥，则使用HuggingFaceConfigUtil中定义的默认值
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = com.pocketgov.aiassitant.util.HuggingFaceConfigUtil.DEFAULT_API_KEY;
        }
        
        return apiKey;
    }
    
    /**
     * 获取模型ID
     * 
     * @return 模型ID字符串
     */
    public static String getModelId() {
        validateInitialization();
        return prefs.getString(KEY_MODEL_ID, DEFAULT_MODEL_ID);
    }
    
    /**
     * 获取最大输出长度
     * 
     * @return 最大输出长度
     */
    public static int getMaxLength() {
        validateInitialization();
        return prefs.getInt(KEY_MAX_LENGTH, DEFAULT_MAX_LENGTH);
    }
    
    /**
     * 获取温度参数
     * 
     * @return 温度参数值
     */
    public static float getTemperature() {
        validateInitialization();
        return prefs.getFloat(KEY_TEMPERATURE, (float) DEFAULT_TEMPERATURE);
    }
    
    /**
     * 更新配置
     * 
     * @param apiUrl API URL
     * @param apiKey API密钥
     * @param modelId 模型ID
     * @param maxLength 最大长度
     * @param temperature 温度参数
     */
    public static void updateConfiguration(String apiUrl, String apiKey, String modelId, 
                                          int maxLength, float temperature) {
        validateInitialization();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_API_URL, apiUrl);
        editor.putString(KEY_API_KEY, apiKey);
        editor.putString(KEY_MODEL_ID, modelId);
        editor.putInt(KEY_MAX_LENGTH, maxLength);
        editor.putFloat(KEY_TEMPERATURE, temperature);
        editor.apply();
    }
    
    /**
     * 验证HuggingFaceConfig已被初始化
     * 
     * @throws IllegalStateException 如果未调用initialize()方法
     */
    private static void validateInitialization() {
        if (prefs == null) {
            throw new IllegalStateException("HuggingFaceConfig未初始化。请先调用initialize(Context)方法。");
        }
    }
} 