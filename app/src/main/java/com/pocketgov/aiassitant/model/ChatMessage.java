package com.pocketgov.aiassitant.model;

/**
 * 表示聊天中的消息
 */
public class ChatMessage {
    // 消息类型：用户消息或AI消息
    public enum MessageType {
        USER,
        AI
    }

    private String messageId;
    private String content;
    private MessageType type;
    private long timestamp;

    /**
     * 创建新的聊天消息
     * 
     * @param messageId 消息ID
     * @param content 消息内容
     * @param type 消息类型 (USER 或 AI)
     * @param timestamp 消息时间戳
     */
    public ChatMessage(String messageId, String content, MessageType type, long timestamp) {
        this.messageId = messageId;
        this.content = content;
        this.type = type;
        this.timestamp = timestamp;
    }

    /**
     * 创建用户消息的快捷方法
     * 
     * @param content 消息内容
     * @return 用户类型的消息对象
     */
    public static ChatMessage createUserMessage(String content) {
        return new ChatMessage(
                String.valueOf(System.currentTimeMillis()),
                content,
                MessageType.USER,
                System.currentTimeMillis()
        );
    }

    /**
     * 创建AI消息的快捷方法
     * 
     * @param content 消息内容
     * @return AI类型的消息对象
     */
    public static ChatMessage createAiMessage(String content) {
        return new ChatMessage(
                String.valueOf(System.currentTimeMillis()),
                content,
                MessageType.AI,
                System.currentTimeMillis()
        );
    }

    // Getters
    public String getMessageId() {
        return messageId;
    }

    public String getContent() {
        return content;
    }

    public MessageType getType() {
        return type;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isUserMessage() {
        return type == MessageType.USER;
    }

    public boolean isAiMessage() {
        return type == MessageType.AI;
    }
} 