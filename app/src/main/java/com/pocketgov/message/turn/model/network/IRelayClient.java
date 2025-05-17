package com.pocketgov.message.turn.model.network;

import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.model.callback.ChatListCallback;
import com.pocketgov.message.turn.model.callback.MessageListCallback;
import com.pocketgov.message.turn.model.MessageDTO;

/**
 * The IRelayClient interface defines the methods
 * for sending messages, listening to changes, and retrieving chat and message data.
 *
 * @author Zhongwei Zhang @u7873779
 */
public interface IRelayClient {
    boolean sendMessage(MessageDTO messageDTO);
    void listenToChanges(String path, ValueEventListener listener);
    void removeListener(String path, ValueEventListener listener);

    void getMessagesByChatId(String chatId,MessageListCallback callback);
    void getChatsByUserId(String userId, ChatListCallback callback);
    void clearUnread(String chatId, String userId);
}
