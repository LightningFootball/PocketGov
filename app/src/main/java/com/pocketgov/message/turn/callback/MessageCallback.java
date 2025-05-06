package com.pocketgov.message.turn.callback;

import com.pocketgov.message.turn.model.Message;
/**
 * The MessageCallback interface defines the callback methods for receiving message data.
 *
 * @author Zhongwei Zhang
 */
public interface MessageCallback {
    void onMessageReceived(Message message);
    void onError(String error);
}
