package com.pocketgov.message.view.fragment;

import com.pocketgov.authentication.model.Authentication;

/**
 * ChatFragment与宿主Activity之间的通信接口
 * 宿主Activity需要实现此接口以提供认证信息
 * 
 * @author Junling Yu, Zhongwei Zhang
 */
public interface ChatFragmentAdapter {
    
    /**
     * 获取认证对象
     * 
     * @return Authentication实例
     */
    Authentication getAuthentication();
    
    /**
     * 当用户关闭聊天窗口时的回调
     * 
     * @param chatId 关闭的聊天ID
     */
    void onChatClosed(String chatId);
    
    /**
     * 当收到新消息时的回调
     * 
     * @param chatId 收到消息的聊天ID
     */
    void onNewMessageReceived(String chatId);
} 