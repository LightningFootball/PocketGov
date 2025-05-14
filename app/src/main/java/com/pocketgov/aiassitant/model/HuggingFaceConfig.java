package com.pocketgov.aiassitant.model;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Configuration manager for the Hugging Face API
 * Uses SharedPreferences to store and retrieve runtime configuration values
 * 
 * @author Zerun Li @u8014096
 */
public class HuggingFaceConfig {
    private static final String PREFS_NAME = "huggingface_config";
    
    // Configuration keys
    private static final String KEY_API_URL = "apiUrl";
    private static final String KEY_API_KEY = "apiKey";
    private static final String KEY_MODEL_ID = "modelId";
    private static final String KEY_MAX_LENGTH = "maxLength";
    private static final String KEY_TEMPERATURE = "temperature";
    
    // Default values
    private static final String DEFAULT_API_URL = "https://api-inference.huggingface.co/models/";
    private static final String DEFAULT_API_KEY = ""; // Should be retrieved from secure storage or user input
    private static final String DEFAULT_MODEL_ID = "gpt2";
    private static final int DEFAULT_MAX_LENGTH = 500;
    private static final double DEFAULT_TEMPERATURE = 0.7;
    
    private static SharedPreferences prefs;
    
    /**
     * Initializes HuggingFaceConfig with the application context
     * This method should be called once during application startup
     * 
     * @param context The application context
     */
    public static void initialize(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * Gets the API URL
     * 
     * @return API URL string
     */
    public static String getApiUrl() {
        validateInitialization();
        return prefs.getString(KEY_API_URL, DEFAULT_API_URL);
    }
    
    /**
     * Gets the API key
     * 
     * @return API key string
     */
    public static String getApiKey() {
        validateInitialization();
        // First try to get API key from SharedPreferences
        String apiKey = prefs.getString(KEY_API_KEY, null);
        
        // If API key is not saved in SharedPreferences, use the default value defined in HuggingFaceConfigUtil
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = com.pocketgov.aiassitant.util.HuggingFaceConfigUtil.DEFAULT_API_KEY;
        }
        
        return apiKey;
    }
    
    /**
     * Gets the model ID
     * 
     * @return Model ID string
     */
    public static String getModelId() {
        validateInitialization();
        return prefs.getString(KEY_MODEL_ID, DEFAULT_MODEL_ID);
    }
    
    /**
     * Gets the maximum output length
     * 
     * @return Maximum output length
     */
    public static int getMaxLength() {
        validateInitialization();
        return prefs.getInt(KEY_MAX_LENGTH, DEFAULT_MAX_LENGTH);
    }
    
    /**
     * Gets the temperature parameter
     * 
     * @return Temperature parameter value
     */
    public static float getTemperature() {
        validateInitialization();
        return prefs.getFloat(KEY_TEMPERATURE, (float) DEFAULT_TEMPERATURE);
    }
    
    /**
     * Updates the configuration
     * 
     * @param apiUrl API URL
     * @param apiKey API key
     * @param modelId Model ID
     * @param maxLength Maximum length
     * @param temperature Temperature parameter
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
     * Validates that HuggingFaceConfig has been initialized
     * 
     * @throws IllegalStateException if initialize() method has not been called
     */
    private static void validateInitialization() {
        if (prefs == null) {
            throw new IllegalStateException("HuggingFaceConfig has not been initialized. Please call initialize(Context) first.");
        }
    }
} 