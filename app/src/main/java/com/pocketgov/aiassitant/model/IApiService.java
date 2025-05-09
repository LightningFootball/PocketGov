package com.pocketgov.aiassitant.model;

/**
 * API服务接口，定义所有AI模型API服务的通用方法
 */
public interface IApiService {
    
    /**
     * 发送消息到API
     * 
     * @param message 要发送的消息内容
     * @param callback 处理响应的回调
     */
    void sendMessage(String message, ApiServiceFactory.ApiCallback callback);
} 