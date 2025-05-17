package com.pocketgov.aiassitant.model;

/**
 * Represents a message in the chat conversation
 *
 * @author Zerun Li @u8014096
 */
public class ChatMessage {
    private final String messageId;
    private final String content;
    private final MessageType type;
    private final long timestamp;
    /**
     * Creates a new chat message
     *
     * @param messageId message ID
     * @param content   message content
     * @param type      message type (USER or AI)
     * @param timestamp message timestamp
     */
    public ChatMessage(String messageId, String content, MessageType type, long timestamp) {
        this.messageId = messageId;
        this.content = content;
        this.type = type;
        this.timestamp = timestamp;
    }

    /**
     * Convenience method to create a user message
     *
     * @param content message content
     * @return message object of USER type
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
     * Convenience method to create an AI message
     *
     * @param content message content
     * @return message object of AI type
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

    // Message type: user message or AI message
    public enum MessageType {
        USER,
        AI
    }
} 