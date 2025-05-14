package com.pocketgov.aiassitant.model;

import android.util.Log;

/**
 * Factory class for creating API service instances
 * 
 * @author Zerun Li @u8014096
 */
public class ApiServiceFactory {
    private static final String TAG = "ApiServiceFactory";

    /**
     * Creates an API service instance
     * 
     * @param backend backend type, "HuggingFace" or "OpenAI"
     * @return API service instance
     */
    public static IApiService createApiService(String backend) {
        if ("OpenAI".equals(backend)) {
            Log.d(TAG, "Creating OpenAI API service");
            return new OpenAIApiService();
        } else {
            // Default to HuggingFace
            Log.d(TAG, "Creating HuggingFace API service");
            return new HuggingFaceApiService();
        }
    }
    
    /**
     * Generic API callback interface
     */
    public interface ApiCallback {
        /**
         * Called when API request is successful
         * 
         * @param response generated response text
         */
        void onSuccess(String response);
        
        /**
         * Called when API request fails
         * 
         * @param errorMessage error message
         */
        void onFailure(String errorMessage);
    }
} 