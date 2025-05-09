package com.pocketgov.message.turn.model;

import java.util.List;
import java.util.Map;

/**
 * The Chat class represents a chat object with details such as chat ID,
 * last message timestamp, content, sender ID, and unread message count.
 *
 * @author Zhongwei Zhang
 */

public class Chat {
    private String chatId;
    private long lastMessageTimestamp;
    private String lastMessageContent;
    private String lastMessageSenderId;
    private int unreadCounts;
//    private String chatName;
    public Chat(String chatIds,  long lastMessageTimestamp, String lastMessageContent, String lastMessageSenderId, int unreadCounts) {
        this.chatId = chatIds;

        this.lastMessageTimestamp = lastMessageTimestamp;
        this.lastMessageContent = lastMessageContent;
        this.lastMessageSenderId = lastMessageSenderId;
        this.unreadCounts = unreadCounts;
    }
    public Chat() {
    }

    public void setChatIds(String chatIds) {
        this.chatId = chatIds;
    }

    public long getLastMessageTimestamp() {
        return lastMessageTimestamp;
    }

    public void setLastMessageTimestamp(long lastMessageTimestamp) {
        this.lastMessageTimestamp = lastMessageTimestamp;
    }

    public String getLastMessageContent() {
        return lastMessageContent;
    }

    public void setLastMessageContent(String lastMessageContent) {
        this.lastMessageContent = lastMessageContent;
    }

    public String getLastMessageSenderId() {
        return lastMessageSenderId;
    }

    public void setLastMessageSenderId(String lastMessageSenderId) {
        this.lastMessageSenderId = lastMessageSenderId;
    }

    public int getUnreadCounts() {
        return unreadCounts;
    }

    public void setUnreadCounts(int unreadCounts) {
        this.unreadCounts = unreadCounts;
    }

    public String getChatId() {
        return chatId;
    }
    public void setChatId(String chatId) {
        this.chatId = chatId;
    }
}
