package com.pocketgov.message.view.fragment;

import com.pocketgov.authentication.model.Authentication;

/**
 * Communication interface between ChatFragment and host Activity
 * Host Activity needs to implement this interface to provide authentication information
 * 
 * Original by:
 * @author Junling Yu, Zhongwei Zhang
 * 
 * Refined by:
 * @author Zerun Li
 */
public interface ChatFragmentAdapter {
    
    /**
     * Get authentication object
     * 
     * @return Authentication instance
     */
    Authentication getAuthentication();
    
    /**
     * Callback when user closes chat window
     * 
     * @param chatId ID of the closed chat
     */
    void onChatClosed(String chatId);
    
    /**
     * Callback when a new message is received
     * 
     * @param chatId ID of the chat receiving the message
     */
    void onNewMessageReceived(String chatId);
} 