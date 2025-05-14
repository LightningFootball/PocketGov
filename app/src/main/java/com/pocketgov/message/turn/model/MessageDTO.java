package com.pocketgov.message.turn.model;
/**
 * The MessageDTO class represents a Data Transfer Object (DTO) for messages.
 *
 * @author Zhongwei Zhang @u7873779
 */
public class MessageDTO {
    private String content;      // Message content
    private String chatIds;
    private String senderId;
    private String receiverId;
    public MessageDTO(String content, String chatIds, String senderId, String receiverId) {
        this.content = content;
        this.chatIds = chatIds;
        this.senderId = senderId;
        this.receiverId = receiverId;
    }
    public MessageDTO() {
    }

    public void setSenderId(String loginUserId) {
        this.senderId = loginUserId;
    }
    public String getSenderId() {
        return senderId;
    }
    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }
    public String getChatIds() {
        return chatIds;
    }
    public void setChatIds(String chatIds) {
        this.chatIds = chatIds;
    }

    public String getReceiverId() {
        return receiverId;
    }
    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }
}
