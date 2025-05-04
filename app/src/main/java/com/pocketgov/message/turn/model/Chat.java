package com.pocketgov.message.turn.model;

import java.util.List;
import java.util.Map;

public class Chat {
    private String chatIds;
    private long lastMessageTimestamp;
    private String lastMessageContent;
    private String lastMessageSenderId;
    private int unreadCounts;
    public Chat(String chatIds,  long lastMessageTimestamp, String lastMessageContent, String lastMessageSenderId, int unreadCounts) {
        this.chatIds = chatIds;

        this.lastMessageTimestamp = lastMessageTimestamp;
        this.lastMessageContent = lastMessageContent;
        this.lastMessageSenderId = lastMessageSenderId;
        this.unreadCounts = unreadCounts;
    }

    public String getChatIds() {
        return chatIds;
    }

    public long getLastMessageTimestamp() {
        return lastMessageTimestamp;
    }

    public void setLastMessageTimestamp(long lastMessageTimestamp) {
        this.lastMessageTimestamp = lastMessageTimestamp;
    }

    public void setChatIds(String chatIds) {
        this.chatIds = chatIds;
    }

    public Integer getUnreadCounts() {
        return unreadCounts;
    }
}
