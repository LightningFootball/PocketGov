package com.pocketgov.message.turn.callback;

import com.pocketgov.message.turn.model.Message;

import java.util.List;

public interface MessageListCallback {
    void onMessageListReceived(List<Message> messageList);

    void onError(String error);
}
