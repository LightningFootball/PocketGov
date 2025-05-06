package com.pocketgov.message.turn.model;

public class MessageRequest {

    private String content;      // Message content
    private String receiverId;
    private String chatIds;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getReceiverId() {
        return receiverId;
    }
    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }
    public String getChatIds() {
        return chatIds;
    }
    public void setChatIds(String chatIds) {
        this.chatIds = chatIds;
    }
}
