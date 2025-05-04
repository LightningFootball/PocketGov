

package com.pocketgov.message.turn.manager;

import java.util.HashMap;
import java.util.Map;

public class UnreadMessageManager {
    private final Map<String, Integer> unreadCounts = new HashMap<>();


    public void incrementUnread(String chatId) {
        unreadCounts.put(chatId, unreadCounts.getOrDefault(chatId, 0) + 1);
    }


    public void clearUnread(String chatId) {
        unreadCounts.put(chatId, 0);
    }


    public int getUnreadCount(String chatId) {
        return unreadCounts.getOrDefault(chatId, 0);
    }


    public int getTotalUnreadCount() {
        return unreadCounts.values().stream().mapToInt(Integer::intValue).sum();
    }
}
