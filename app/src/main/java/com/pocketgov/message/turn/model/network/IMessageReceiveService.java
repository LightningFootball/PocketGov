package com.pocketgov.message.turn.model.network;

import com.pocketgov.message.turn.model.callback.MessageCallback;

/**
 * The IMessageReceiveService interface defines the methods for receiving messages.
 *
 * @author Zhongwei Zhang @u7873779
 */

public interface IMessageReceiveService {
    IMessageReceiveService create(String chatId, MessageCallback messageCallback);
    void startListening();
    void onDestroy();

}
