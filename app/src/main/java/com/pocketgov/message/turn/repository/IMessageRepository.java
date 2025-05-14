package com.pocketgov.message.turn.repository;

import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import java.util.List;
/**
 * The IMessageRepository interface defines the methods fro managing messages and chats.
 * Contains methods for detaching view, which is used to clean up resources and listeners.
 *
 * @author Zhongwei Zhang @u7873779
 */
public interface IMessageRepository {
    boolean sendMessage(MessageDTO messageDTO);

    void loadInitialMessages(String chatId, MessageListCallback callback);
    void loadInitialChats(String userId, ChatListCallback callback);

    void onMessageReceived(MessageCallback callback);


    void detachView();
}