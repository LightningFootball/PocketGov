package com.pocketgov.message.turn.service;

import com.google.firebase.database.DatabaseError;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.model.Message;
/**
 * The IMessageReceiveService interface defines the methods for receiving messages.
 *
 * @author Zhongwei Zhang
 */

public interface IMessageReceiveService {
    IMessageReceiveService create(String chatId, MessageCallback messageCallback);
    void startListening();
    void onDestroy();

}
