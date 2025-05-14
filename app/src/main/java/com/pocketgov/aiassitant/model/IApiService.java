package com.pocketgov.aiassitant.model;

/**
 * API service interface defining common methods for all AI model API services
 * 
 * @author Zerun Li @u8014096
 */
public interface IApiService {
    
    /**
     * Send message to API
     * 
     * @param message content of the message to be sent
     * @param callback callback to handle the response
     */
    void sendMessage(String message, ApiServiceFactory.ApiCallback callback);
    
    /**
     * Send message with chat history to API
     * 
     * @param messages list of chat messages including history
     * @param callback callback to handle the response
     */
    void sendMessageWithHistory(java.util.List<ChatMessage> messages, ApiServiceFactory.ApiCallback callback);
} 