package com.pocketgov.message.turn.manager;

import com.pocketgov.message.turn.model.Chat;

import java.util.List;

public interface IUnreadMessageManager {
    void incrementUnread(String chatId);

    void clearUnread(String chatId, String userId);

    int getUnreadCount(String chatId);

    int getTotalUnreadCount();

    void detachView();

    void initializeUnreadCount(List<Chat> chatList);
}
