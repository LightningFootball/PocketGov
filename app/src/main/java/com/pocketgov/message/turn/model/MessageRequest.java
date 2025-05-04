package com.pocketgov.message.turn.model;

public class MessageRequest {

    private String content;      // Message content
    private String receiverId;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getReceiverId() {
        return receiverId;
    }

}
