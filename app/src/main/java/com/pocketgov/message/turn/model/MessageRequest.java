package com.pocketgov.message.turn.model;
/**
 * MessageRequest class represents a request to send a message normally from view to presenter.
 *
 * @author Zhongwei Zhang @u7873779
 */
public class MessageRequest {

    private String content;      // Message content
    private String receiverId;
    private String chatIds;
    public MessageRequest(String content, String receiverId, String chatIds) {
        this.content = content;
        this.receiverId = receiverId;
        this.chatIds = chatIds;
    }
    public MessageRequest() {
    }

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
