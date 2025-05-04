package com.pocketgov.message.turn.callback;

import com.pocketgov.message.turn.model.Chat;

import java.util.List;

public interface ChatListCallback {
    void onChatListReceived(List<Chat> chatList);

    void onError(String error);
}
