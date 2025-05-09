package com.pocketgov.aiassitant.model;

import android.util.Log;

/**
 * 工厂类，用于创建API服务实例
 */
public class ApiServiceFactory {
    private static final String TAG = "ApiServiceFactory";

    /**
     * 创建API服务实例
     * 
     * @param backend 后端类型，"HuggingFace" 或 "OpenAI"
     * @return API服务实例
     */
    public static IApiService createApiService(String backend) {
        if ("OpenAI".equals(backend)) {
            Log.d(TAG, "创建OpenAI API服务");
            return new OpenAIApiService();
        } else {
            // 默认使用HuggingFace
            Log.d(TAG, "创建HuggingFace API服务");
            return new HuggingFaceApiService();
        }
    }
    
    /**
     * 通用API回调接口
     */
    public interface ApiCallback {
        /**
         * 当API请求成功时调用
         * 
         * @param response 生成的响应文本
         */
        void onSuccess(String response);
        
        /**
         * 当API请求失败时调用
         * 
         * @param errorMessage 错误消息
         */
        void onFailure(String errorMessage);
    }
} 