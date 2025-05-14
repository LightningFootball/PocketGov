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
 * Utility class for initializing OpenAI API configuration
 * 
 * @author Zerun Li @u8014096
 */
public class OpenAIConfigUtil {
    private static final String TAG = "OpenAIConfigUtil";
    
    // Generate a name-based UUID for the API configuration file
    private static final UUID OPENAI_CONFIG_UUID = IdGenerator.generateNameBasedUuid("openai_api_config");
    
    // Type for JSON serialization/deserialization
    private static final Type CONFIG_MAP_TYPE = new TypeToken<Map<String, Object>>() {}.getType();
    
    // Whether to force reinitialization regardless of whether the configuration exists
    private static final boolean FORCE_REINITIALIZE = true;
    
    // OpenAI API configuration
    public static final String DEFAULT_API_URL = "https://generativelanguage.googleapis.com/v1beta/openai/";
    public static final String DEFAULT_API_KEY = "AIzaSyDJiVrVEhbezIFzOHa2vM2YMs0NQ24qMJ0";
    public static final String DEFAULT_MODEL_ID = "gemini-2.0-flash";
    public static final int DEFAULT_MAX_TOKENS = 500;
    public static final double DEFAULT_TEMPERATURE = 0.7;
    
    // Private constructor to prevent instantiation
    private OpenAIConfigUtil() {
        throw new IllegalStateException("Utility class should not be instantiated");
    }
    
    /**
     * Initializes OpenAI API configuration
     * Writes default configuration if the configuration doesn't exist or FORCE_REINITIALIZE is true
     * 
     * @param storageContract Storage contract implementation
     * @return Whether the initialization was successful
     */
    public static boolean initializeOpenAIConfig(StorageContract storageContract) {
        // Check whether to force reinitialization
        if (FORCE_REINITIALIZE) {
            Log.d(TAG, "Force reinitialization is set to true, proceeding with configuration writing, UUID: " + OPENAI_CONFIG_UUID);
        } else {
            // Try to read existing configuration
            StorageRequest<Map<String, Object>> readRequest = new StorageRequest.Builder<Map<String, Object>>()
                    .operationType(OperationType.READ)
                    .storageType(StorageType.STRUCTURED)
                    .uuid(OPENAI_CONFIG_UUID)
                    .classType(CONFIG_MAP_TYPE)
                    .build();
                    
            try {
                StorageResponse<Map<String, Object>> readResponse = storageContract.executeRequest(readRequest);
                // If the configuration already exists and contains all necessary fields, initialization is not needed
                if (readResponse.isSuccess() && readResponse.getData() != null && isValidConfig(readResponse.getData())) {
                    Log.d(TAG, "OpenAI API configuration already exists, UUID: " + OPENAI_CONFIG_UUID + ". Skipping initialization.");
                    return true;
                } else if (readResponse.isSuccess() && readResponse.getData() != null) {
                    // Configuration exists but is incomplete, rewrite it
                    Log.d(TAG, "OpenAI API configuration exists but is incomplete, UUID: " + OPENAI_CONFIG_UUID + ". Proceeding with initialization.");
                } else {
                    // Configuration does not exist, write it
                    Log.d(TAG, "OpenAI API configuration not found, UUID: " + OPENAI_CONFIG_UUID + ". Proceeding with initialization.");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error checking OpenAI API configuration, UUID: " + OPENAI_CONFIG_UUID + ". Proceeding with initialization. Error: " + e.getMessage());
            }
        }
        
        // Generate and write default configuration
        Log.d(TAG, "Initializing/overwriting OpenAI API configuration, UUID: " + OPENAI_CONFIG_UUID);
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
                Log.e(TAG, "Failed to initialize OpenAI API configuration: " + writeResponse.getMessage());
            } else {
                Log.d(TAG, "Successfully wrote OpenAI API configuration, UUID: " + OPENAI_CONFIG_UUID);
            }
            return writeResponse.isSuccess();
        } catch (Exception e) {
            Log.e(TAG, "Error writing OpenAI API configuration, UUID: " + OPENAI_CONFIG_UUID);
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Checks if the configuration contains all necessary fields
     * 
     * @param config Configuration Map
     * @return Whether the configuration is valid
     */
    private static boolean isValidConfig(Map<String, Object> config) {
        return config.containsKey("apiUrl") && 
               config.containsKey("apiKey") && 
               config.containsKey("modelId") && 
               config.containsKey("maxTokens") && 
               config.containsKey("temperature");
    }
    
    /**
     * Creates default configuration Map
     * 
     * @return Map containing default configuration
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
     * Reads OpenAI API configuration
     * 
     * @param storageContract Storage contract implementation
     * @return Configuration Map, returns default configuration if reading fails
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
            Log.e(TAG, "Error reading OpenAI API configuration: " + e.getMessage());
        }
        
        // If reading fails, return default configuration
        return createDefaultConfig();
    }
} 