package com.pocketgov.message.turn.model.callback;

import com.pocketgov.message.turn.model.Chat;

import java.util.List;
/**
 * The ChatListCallback interface defines the callback methods for receiving chat list data.
 *
 * @author Zhongwei Zhang @u7873779
 */
public interface ChatListCallback {
    void onChatListReceived(List<Chat> chatList);

    void onError(String error);
}
