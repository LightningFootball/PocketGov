package com.pocketgov.message.turn.network;

import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;

public interface IRelayClient {
    void sendMessage(MessageDTO messageDTO) ;
    void listenToChanges(String path, ValueEventListener listener) ;
    void removeListener(String path, ValueEventListener listener) ;
}
