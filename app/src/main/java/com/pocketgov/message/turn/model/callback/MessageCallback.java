package com.pocketgov.message.turn.model.callback;

import com.pocketgov.message.turn.model.Message;
/**
 * The MessageCallback interface defines the callback methods for receiving message data.
 *
 * @author Zhongwei Zhang @u7873779
 */
public interface MessageCallback {
    void onMessageReceived(Message message);
    void onError(String error);
}
