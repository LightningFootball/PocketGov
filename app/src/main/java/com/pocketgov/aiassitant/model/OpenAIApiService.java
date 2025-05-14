package com.pocketgov.aiassitant.model;

import android.util.Log;

import org.json.JSONArray;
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
 * Service for communicating with OpenAI/Gemini API
 * Uses OpenAI-compatible interface to access Google Gemini API
 * 
 * @author Zerun Li @u8014096
 */
public class OpenAIApiService implements IApiService {
    private static final String TAG = "OpenAIApiService";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    
    private final OkHttpClient client;
    private final String apiUrl;
    private final String apiKey;
    private final String modelId;
    
    /**
     * Creates a new instance of OpenAIApiService
     */
    public OpenAIApiService() {
        // Create OkHttpClient with timeout settings
        this.client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
        
        // Get API settings from configuration
        this.apiUrl = OpenAIConfig.getApiUrl() + "chat/completions";
        this.apiKey = OpenAIConfig.getApiKey();
        this.modelId = OpenAIConfig.getModelId();
        
        // Log API configuration information (without the actual API key value)
        Log.d(TAG, "API URL: " + apiUrl);
        Log.d(TAG, "Model ID: " + modelId);
        Log.d(TAG, "API Key is set: " + (apiKey != null && !apiKey.isEmpty()));
    }
    
    /**
     * Sends a message to the OpenAI/Gemini API
     * 
     * @param message The message content to send
     * @param callback The callback to handle the response
     */
    @Override
    public void sendMessage(String message, final ApiServiceFactory.ApiCallback callback) {
        try {
            // Create messages array
            JSONArray messagesArray = new JSONArray();
            
            // Add system message
            JSONObject systemMessage = new JSONObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are a helpful assistant.");
            messagesArray.put(systemMessage);
            
            // Add user message
            JSONObject userMessage = new JSONObject();
            userMessage.put("role", "user");
            userMessage.put("content", message);
            messagesArray.put(userMessage);
            
            // Create main JSONObject
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("model", modelId);
            jsonBody.put("messages", messagesArray);
            jsonBody.put("max_tokens", OpenAIConfig.getMaxTokens());
            jsonBody.put("temperature", OpenAIConfig.getTemperature());
            
            // 其余部分调用sendJsonRequest
            sendJsonRequest(jsonBody, callback);
        } catch (JSONException e) {
            Log.e(TAG, "Failed to build JSON request", e);
            callback.onFailure("Failed to build request: " + e.getMessage());
        }
    }
    
    /**
     * 发送包含完整历史记录的消息
     * 
     * @param messages 完整的消息历史
     * @param callback 处理响应的回调
     */
    @Override
    public void sendMessageWithHistory(java.util.List<ChatMessage> messages, final ApiServiceFactory.ApiCallback callback) {
        try {
            // 创建消息数组
            JSONArray messagesArray = new JSONArray();
            
            // 添加系统消息
            JSONObject systemMessage = new JSONObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are a helpful assistant.");
            messagesArray.put(systemMessage);
            
            Log.d(TAG, "Adding system message with role: system");
            
            // 添加历史消息
            for (ChatMessage chatMessage : messages) {
                JSONObject messageObj = new JSONObject();
                String role = "";
                
                // 根据消息类型设置角色
                if (chatMessage.isUserMessage()) {
                    role = "user";
                    messageObj.put("role", role);
                } else if (chatMessage.isAiMessage()) {
                    role = "assistant";
                    messageObj.put("role", role);
                }
                
                Log.d(TAG, "Adding message with role: " + role + ", content length: " + 
                    (chatMessage.getContent() != null ? chatMessage.getContent().length() : 0) + " chars");
                
                // 检查内容长度，如果太长可能需要截断
                String content = chatMessage.getContent();
                // 限制在50000字符以内，避免传输过大的数据
                if (content != null && content.length() > 50000) {
                    Log.w(TAG, "Message content exceeds 50000 characters, truncating...");
                    content = content.substring(0, 50000) + "... [Message content exceeds 50000 characters, truncating...]";
                }
                
                messageObj.put("content", content);
                messagesArray.put(messageObj);
            }
            
            // 创建主JSONObject
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("model", modelId);
            jsonBody.put("messages", messagesArray);
            jsonBody.put("max_tokens", OpenAIConfig.getMaxTokens());
            jsonBody.put("temperature", OpenAIConfig.getTemperature());
            
            // 记录消息数量
            Log.d(TAG, "Sending request with " + messagesArray.length() + " messages");
            
            // 发送请求
            sendJsonRequest(jsonBody, callback);
        } catch (JSONException e) {
            Log.e(TAG, "Failed to build JSON request", e);
            callback.onFailure("Failed to build request: " + e.getMessage());
        }
    }
    
    /**
     * 发送JSON请求到API
     * 
     * @param jsonBody JSON请求体
     * @param callback 回调处理响应
     */
    private void sendJsonRequest(JSONObject jsonBody, final ApiServiceFactory.ApiCallback callback) {
        // 转换为字符串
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
        
        Request request = new Request.Builder()
                .url(apiUrl)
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
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "Failed to read error response body", e);
                    }
                    String detailedError = "API Error: " + response.code() + " " + response.message();
                    
                    // Provide more specific error information based on status code
                    if (response.code() == 401) {
                        detailedError += "\nPossible cause: Invalid or unset API key";
                    } else if (response.code() == 404) {
                        detailedError += "\nPossible cause: API endpoint error";
                    } else if (response.code() == 429) {
                        detailedError += "\nPossible cause: API rate limit exceeded";
                    }
                    
                    if (!errorBody.isEmpty()) {
                        try {
                            JSONObject errorJson = new JSONObject(errorBody);
                            if (errorJson.has("error")) {
                                if (errorJson.get("error") instanceof JSONObject) {
                                    JSONObject error = errorJson.getJSONObject("error");
                                    if (error.has("message")) {
                                        detailedError += "\nError details: " + error.getString("message");
                                    }
                                } else {
                                    detailedError += "\nError details: " + errorJson.getString("error");
                                }
                            } else {
                                detailedError += "\nError response: " + errorBody;
                            }
                        } catch (JSONException e) {
                            detailedError += "\nError response: " + errorBody;
                        }
                    }
                    Log.e(TAG, detailedError);
                    callback.onFailure(detailedError);
                    return;
                }
                
                try {
                    String responseBody = response.body().string();
                    Log.d(TAG, "API response: " + responseBody);
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    
                    // Parse OpenAI/Gemini API response
                    JSONArray choicesArray = jsonResponse.getJSONArray("choices");
                    if (choicesArray.length() > 0) {
                        JSONObject firstChoice = choicesArray.getJSONObject(0);
                        JSONObject messageObj = firstChoice.getJSONObject("message");
                        String content = messageObj.getString("content");
                        callback.onSuccess(content);
                    } else {
                        callback.onFailure("API returned empty response");
                    }
                } catch (JSONException e) {
                    Log.e(TAG, "Failed to parse API response", e);
                    callback.onFailure("Failed to parse response: " + e.getMessage());
                }
            }
        });
    }
} 