package com.pocketgov.aiassitant;

import com.pocketgov.aiassitant.model.ChatMessage;

import java.util.List;

/**
 * 定义AI助手功能的View和Presenter之间的契约
 */
public interface AiassitantContract {

    /**
     * 定义View层可用的操作
     */
    interface View {
        /**
         * 显示消息列表
         * @param messages 消息列表
         */
        void displayMessages(List<ChatMessage> messages);

        /**
         * 添加新消息到UI
         * @param message 新消息
         */
        void addMessage(ChatMessage message);

        /**
         * 显示加载状态
         */
        void showLoading();

        /**
         * 隐藏加载状态
         */
        void hideLoading();

        /**
         * 显示错误信息
         * @param errorMessage 错误信息
         */
        void showError(String errorMessage);

        /**
         * 清空输入框
         */
        void clearInput();

        /**
         * 启用发送按钮
         */
        void enableSendButton();

        /**
         * 禁用发送按钮
         */
        void disableSendButton();
    }

    /**
     * 定义Presenter层可用的操作
     */
    interface Presenter {
        /**
         * 设置View
         * @param view View接口
         */
        void attachView(View view);

        /**
         * 分离View
         */
        void detachView();

        /**
         * 初始化聊天
         * @param contextJson 背景上下文JSON
         */
        void initChat(String contextJson);

        /**
         * 发送用户消息
         * @param messageText 用户消息文本
         */
        void sendUserMessage(String messageText);

        /**
         * 获取所有消息
         * @return 消息列表
         */
        List<ChatMessage> getAllMessages();
    }
}
