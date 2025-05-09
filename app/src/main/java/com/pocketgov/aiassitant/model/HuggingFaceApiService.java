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
 * 提供与Hugging Face API通信的服务
 */
public class HuggingFaceApiService implements IApiService {
    private static final String TAG = "HuggingFaceApiService";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    
    private final OkHttpClient client;
    private final String apiUrl;
    private final String apiKey;
    private final String modelId;
    
    /**
     * 创建新的HuggingFaceApiService实例
     */
    public HuggingFaceApiService() {
        // 创建带有超时设置的OkHttpClient
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        
        // 从配置中获取API设置
        this.apiUrl = HuggingFaceConfig.getApiUrl();
        this.apiKey = HuggingFaceConfig.getApiKey();
        this.modelId = HuggingFaceConfig.getModelId();
        
        // 日志记录API配置信息（不包含具体API密钥值）
        Log.d(TAG, "API URL: " + apiUrl);
        Log.d(TAG, "Model ID: " + modelId);
        Log.d(TAG, "API Key已设置: " + (apiKey != null && !apiKey.isEmpty()));
    }
    
    /**
     * 发送消息到Hugging Face API
     * 
     * @param message 要发送的消息内容
     * @param callback 处理响应的回调
     */
    @Override
    public void sendMessage(String message, final ApiServiceFactory.ApiCallback callback) {
        try {
            // 创建参数JSONObject
            JSONObject parameters = new JSONObject();
            parameters.put("max_length", (int)HuggingFaceConfig.getMaxLength());
            parameters.put("temperature", (double)HuggingFaceConfig.getTemperature());
            
            // 创建主JSONObject
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("inputs", message);
            jsonBody.put("parameters", parameters);
            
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
            
            // 构建完整的URL（基本URL + 模型ID）
            String fullUrl = apiUrl + modelId;
            Log.d(TAG, "发送请求到URL: " + fullUrl); // 添加日志以便调试
            
            Request request = new Request.Builder()
                    .url(fullUrl)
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
                                
                                // 检测HTML响应
                                if (errorBody.trim().startsWith("<!DOCTYPE html>") || 
                                    errorBody.trim().startsWith("<html>")) {
                                    Log.e(TAG, "收到HTML响应而不是JSON，可能是API端点错误或权限问题");
                                }
                            }
                        } catch (IOException e) {
                            Log.e(TAG, "读取错误响应体失败", e);
                        }
                        String detailedError = "API错误: " + response.code() + " " + response.message();
                        
                        // 根据状态码提供更具体的错误信息
                        if (response.code() == 401) {
                            detailedError += "\n可能原因: API密钥无效或未设置";
                        } else if (response.code() == 404) {
                            detailedError += "\n可能原因: 模型ID错误或API端点错误";
                        }
                        
                        if (!errorBody.isEmpty()) {
                            try {
                                JSONObject errorJson = new JSONObject(errorBody);
                                if (errorJson.has("error")) {
                                    detailedError += "\n错误详情: " + errorJson.getString("error");
                                } else {
                                    detailedError += "\n错误响应: " + errorBody;
                                }
                            } catch (JSONException e) {
                                // 如果不是JSON格式，可能是HTML响应
                                if (errorBody.contains("<html>")) {
                                    detailedError += "\n收到HTML响应而非API响应，请检查API端点配置";
                                } else {
                                    detailedError += "\n错误响应: " + errorBody;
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
                        // 适当解析响应，根据HuggingFace API的返回格式调整
                        String generatedText = jsonResponse.getString("generated_text");
                        callback.onSuccess(generatedText);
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