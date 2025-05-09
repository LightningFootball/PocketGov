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
 * 提供与OpenAI/Gemini API通信的服务
 * 使用OpenAI兼容接口访问Google Gemini API
 */
public class OpenAIApiService implements IApiService {
    private static final String TAG = "OpenAIApiService";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    
    private final OkHttpClient client;
    private final String apiUrl;
    private final String apiKey;
    private final String modelId;
    
    /**
     * 创建新的OpenAIApiService实例
     */
    public OpenAIApiService() {
        // 创建带有超时设置的OkHttpClient
        this.client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
        
        // 从配置中获取API设置
        this.apiUrl = OpenAIConfig.getApiUrl() + "chat/completions";
        this.apiKey = OpenAIConfig.getApiKey();
        this.modelId = OpenAIConfig.getModelId();
        
        // 日志记录API配置信息（不包含具体API密钥值）
        Log.d(TAG, "API URL: " + apiUrl);
        Log.d(TAG, "Model ID: " + modelId);
        Log.d(TAG, "API Key已设置: " + (apiKey != null && !apiKey.isEmpty()));
    }
    
    /**
     * 发送消息到OpenAI/Gemini API
     * 
     * @param message 要发送的消息内容
     * @param callback 处理响应的回调
     */
    @Override
    public void sendMessage(String message, final ApiServiceFactory.ApiCallback callback) {
        try {
            // 创建消息数组
            JSONArray messagesArray = new JSONArray();
            
            // 添加系统消息
            JSONObject systemMessage = new JSONObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are a helpful assistant.");
            messagesArray.put(systemMessage);
            
            // 添加用户消息
            JSONObject userMessage = new JSONObject();
            userMessage.put("role", "user");
            userMessage.put("content", message);
            messagesArray.put(userMessage);
            
            // 创建主JSONObject
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("model", modelId);
            jsonBody.put("messages", messagesArray);
            jsonBody.put("max_tokens", OpenAIConfig.getMaxTokens());
            jsonBody.put("temperature", OpenAIConfig.getTemperature());
            
            // 转换为字符串
            String jsonString;
            try {
                jsonString = jsonBody.toString();
                Log.d(TAG, "生成的JSON请求体: " + jsonString);
            } catch (StackOverflowError e) {
                Log.e(TAG, "生成JSON字符串时发生栈溢出错误", e);
                callback.onFailure("构建JSON请求失败: 栈溢出错误");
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
                    Log.e(TAG, "API请求失败", e);
                    callback.onFailure("网络请求失败: " + e.getMessage());
                }
                
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        String errorBody = "";
                        try {
                            if (response.body() != null) {
                                errorBody = response.body().string();
                                Log.e(TAG, "API错误响应体: " + errorBody);
                            }
                        } catch (IOException e) {
                            Log.e(TAG, "读取错误响应体失败", e);
                        }
                        String detailedError = "API错误: " + response.code() + " " + response.message();
                        
                        // 根据状态码提供更具体的错误信息
                        if (response.code() == 401) {
                            detailedError += "\n可能原因: API密钥无效或未设置";
                        } else if (response.code() == 404) {
                            detailedError += "\n可能原因: API端点错误";
                        } else if (response.code() == 429) {
                            detailedError += "\n可能原因: 超出API速率限制";
                        }
                        
                        if (!errorBody.isEmpty()) {
                            try {
                                JSONObject errorJson = new JSONObject(errorBody);
                                if (errorJson.has("error")) {
                                    if (errorJson.get("error") instanceof JSONObject) {
                                        JSONObject error = errorJson.getJSONObject("error");
                                        if (error.has("message")) {
                                            detailedError += "\n错误详情: " + error.getString("message");
                                        }
                                    } else {
                                        detailedError += "\n错误详情: " + errorJson.getString("error");
                                    }
                                } else {
                                    detailedError += "\n错误响应: " + errorBody;
                                }
                            } catch (JSONException e) {
                                detailedError += "\n错误响应: " + errorBody;
                            }
                        }
                        Log.e(TAG, detailedError);
                        callback.onFailure(detailedError);
                        return;
                    }
                    
                    try {
                        String responseBody = response.body().string();
                        Log.d(TAG, "API响应: " + responseBody);
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        
                        // 解析OpenAI/Gemini API响应
                        JSONArray choicesArray = jsonResponse.getJSONArray("choices");
                        if (choicesArray.length() > 0) {
                            JSONObject firstChoice = choicesArray.getJSONObject(0);
                            JSONObject messageObj = firstChoice.getJSONObject("message");
                            String content = messageObj.getString("content");
                            callback.onSuccess(content);
                        } else {
                            callback.onFailure("API返回的响应为空");
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "解析API响应失败", e);
                        callback.onFailure("解析响应失败: " + e.getMessage());
                    }
                }
            });
        } catch (JSONException e) {
            Log.e(TAG, "构建JSON请求失败", e);
            callback.onFailure("构建请求失败: " + e.getMessage());
        }
    }
} 