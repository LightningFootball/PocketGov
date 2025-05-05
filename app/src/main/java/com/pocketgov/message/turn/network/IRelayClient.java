package com.pocketgov.message.turn.network;

import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;

import java.util.List;

public interface IRelayClient {
    void sendMessage(MessageDTO messageDTO);
    void listenToChanges(String path, ValueEventListener listener);
    void removeListener(String path, ValueEventListener listener);

    void getMessagesByChatId(String chatId,MessageListCallback callback);
    void getChatsByUserId(String userId, ChatListCallback callback);
    void clearUnread(String chatId, String userId);
}
