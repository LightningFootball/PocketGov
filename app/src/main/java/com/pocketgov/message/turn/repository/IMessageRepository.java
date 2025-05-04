package com.pocketgov.message.turn.repository;

import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import java.util.List;

public interface IMessageRepository {
    boolean sendMessage(MessageDTO messageDTO);

    void loadInitialMessages(String chatId, MessageListCallback callback);
    void loadInitialChats(String userId, ChatListCallback callback);

    void onMessageReceived(MessageCallback callback);


    void detachView();
}