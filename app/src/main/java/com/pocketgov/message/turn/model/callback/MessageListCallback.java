package com.pocketgov.message.turn.model.callback;

import com.pocketgov.message.turn.model.Message;

import java.util.List;
/**
 * The MessageListCallback interface defines the callback methods for receiving message list data.
 *
 * @author Zhongwei Zhang @u7873779
 */
public interface MessageListCallback {
    void onMessageListReceived(List<Message> messageList);

    void onError(String error);
}
