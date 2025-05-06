package com.pocketgov.message.turn.callback;

import com.pocketgov.message.turn.model.Message;

public interface MessageCallback {
    void onMessageReceived(Message message);
    void onError(String error);
}
