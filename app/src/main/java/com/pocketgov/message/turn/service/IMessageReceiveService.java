package com.pocketgov.message.turn.service;

import com.google.firebase.database.DatabaseError;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.model.Message;

public interface IMessageReceiveService {
    IMessageReceiveService create(String chatId, MessageCallback messageCallback);
    void startListening();
    void onDestroy();

}
