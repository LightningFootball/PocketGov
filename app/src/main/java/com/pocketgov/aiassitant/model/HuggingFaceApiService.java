package com.pocketgov.aiassitant.model;

import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Service for communicating with the Hugging Face API
 *
 * @author Zerun Li @u8014096
 */
public class HuggingFaceApiService implements IApiService {
    private static final String TAG = "HuggingFaceApiService";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client;
    private final String apiUrl;
    private final String apiKey;
    private final String modelId;

    /**
     * Creates a new instance of HuggingFaceApiService
     */
    public HuggingFaceApiService() {
        // Create OkHttpClient with timeout settings
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        // Get API settings from configuration
        this.apiUrl = HuggingFaceConfig.getApiUrl();
        this.apiKey = HuggingFaceConfig.getApiKey();
        this.modelId = HuggingFaceConfig.getModelId();

        // Log API configuration information (without the actual API key value)
        Log.d(TAG, "API URL: " + apiUrl);
        Log.d(TAG, "Model ID: " + modelId);
        Log.d(TAG, "API Key is set: " + (apiKey != null && !apiKey.isEmpty()));
    }

    /**
     * Sends a message to the Hugging Face API
     *
     * @param message  The message content to send
     * @param callback The callback to handle the response
     */
    @Override
    public void sendMessage(String message, final ApiServiceFactory.ApiCallback callback) {
        try {
            // Create parameters JSONObject
            JSONObject parameters = new JSONObject();
            parameters.put("max_length", HuggingFaceConfig.getMaxLength());
            parameters.put("temperature", HuggingFaceConfig.getTemperature());

            // Create main JSONObject
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("inputs", message);
            jsonBody.put("parameters", parameters);

            // Call sendJsonRequest method for the rest
            sendJsonRequest(jsonBody, callback);
        } catch (JSONException e) {
            Log.e(TAG, "Failed to build JSON request", e);
            callback.onFailure("Failed to build request: " + e.getMessage());
        }
    }

    /**
     * Send a message with complete history to the Hugging Face API
     *
     * @param messages Complete message history
     * @param callback Callback to handle the response
     */
    @Override
    public void sendMessageWithHistory(java.util.List<ChatMessage> messages, final ApiServiceFactory.ApiCallback callback) {
        try {
            // For Hugging Face API, we need to format the message history as a single text
            StringBuilder conversationText = new StringBuilder();

            // Add all history messages to the conversation text
            for (ChatMessage chatMessage : messages) {
                if (chatMessage.isUserMessage()) {
                    conversationText.append("User: ").append(chatMessage.getContent()).append("\n");
                } else if (chatMessage.isAiMessage()) {
                    conversationText.append("Assistant: ").append(chatMessage.getContent()).append("\n");
                }
            }

            // Add a prompt to continue the conversation
            conversationText.append("Assistant: ");

            // Create parameters JSONObject
            JSONObject parameters = new JSONObject();
            parameters.put("max_length", HuggingFaceConfig.getMaxLength());
            parameters.put("temperature", HuggingFaceConfig.getTemperature());

            // Create main JSONObject
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("inputs", conversationText.toString());
            jsonBody.put("parameters", parameters);

            // Call sendJsonRequest method for the rest
            sendJsonRequest(jsonBody, callback);
        } catch (JSONException e) {
            Log.e(TAG, "Failed to build JSON request", e);
            callback.onFailure("Failed to build request: " + e.getMessage());
        }
    }

    /**
     * Send a JSON request to the API
     *
     * @param jsonBody JSON request body
     * @param callback  Callback to handle the response
     */
    private void sendJsonRequest(JSONObject jsonBody, final ApiServiceFactory.ApiCallback callback) {
        // Convert to string
        String jsonString;
        try {
            jsonString = jsonBody.toString();
            Log.d(TAG, "Generated JSON request body: " + jsonString);
        } catch (StackOverflowError e) {
            Log.e(TAG, "Stack overflow error occurred when generating JSON string", e);
            callback.onFailure("Failed to build JSON request: Stack overflow error");
            return;
        }

        RequestBody body = RequestBody.create(jsonString, JSON);

        // Build the complete URL (base URL + model ID)
        String fullUrl = apiUrl + modelId;
        Log.d(TAG, "Sending request to URL: " + fullUrl); // Add log for debugging

        Request request = new Request.Builder()
                .url(fullUrl)
                .post(body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "API request failed", e);
                callback.onFailure("Network request failed: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    String errorBody = "";
                    try {
                        if (response.body() != null) {
                            errorBody = response.body().string();
                            Log.e(TAG, "API error response body: " + errorBody);

                            // Check for HTML response
                            if (errorBody.trim().startsWith("<!DOCTYPE html>") ||
                                    errorBody.trim().startsWith("<html>")) {
                                Log.e(TAG, "Received HTML response instead of JSON, possibly an API endpoint error or permission issue");
                            }
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "Failed to read error response body", e);
                    }
                    String detailedError = "API Error: " + response.code() + " " + response.message();

                    // Provide more specific error information based on status code
                    if (response.code() == 401) {
                        detailedError += "\nPossible cause: Invalid or unset API key";
                    } else if (response.code() == 404) {
                        detailedError += "\nPossible cause: Incorrect model ID or API endpoint";
                    }

                    if (!errorBody.isEmpty()) {
                        try {
                            JSONObject errorJson = new JSONObject(errorBody);
                            if (errorJson.has("error")) {
                                detailedError += "\nError details: " + errorJson.getString("error");
                            } else {
                                detailedError += "\nError response: " + errorBody;
                            }
                        } catch (JSONException e) {
                            // If it's not JSON format, it might be an HTML response
                            if (errorBody.contains("<html>")) {
                                detailedError += "\nReceived HTML response instead of API response, please check API endpoint configuration";
                            } else {
                                detailedError += "\nError response: " + errorBody;
                            }
                        }
                    }
                    Log.e(TAG, detailedError);
                    callback.onFailure(detailedError);
                    return;
                }

                try {
                    String responseBody = response.body().string();
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    // Parse the response appropriately, adjust according to the Hugging Face API return format
                    String generatedText = jsonResponse.getString("generated_text");
                    callback.onSuccess(generatedText);
                } catch (JSONException e) {
                    Log.e(TAG, "Failed to parse API response", e);
                    callback.onFailure("Failed to parse response: " + e.getMessage());
                }
            }
        });
    }
} 