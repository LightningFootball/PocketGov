package com.pocketgov.message.turn.model;

/**
 * The Message class represents a message object with full details
 * such as message ID, content, sender ID, receiver ID, and timestamp.
 *
 * @author Zhongwei Zhang @u7873779
 */
public class Message {
    private String messageId;    // Unique message ID (Firebase push key)
    private String content;      // Message content
    private String chatId;
    private String senderId;
    private String receiverId;
    private long timestamp;      // Timestamp (Firebase ServerValue.TIMESTAMP)


    public Message(String messageId, String content, String chatId, String senderId, String receiverId, long timestamp) {
        this.messageId = messageId;
        this.content = content;
        this.chatId = chatId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.timestamp = timestamp;

    }
    public Message() {
    }

    public void setChatId(String chatIds) {
        this.chatId = chatIds;
    }
    public String getChatId() {
        return chatId;
    }
    public String getMessageId() {
        return messageId;
    }
   public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }



}


