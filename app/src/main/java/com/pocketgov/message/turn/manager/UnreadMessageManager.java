

package com.pocketgov.message.turn.manager;

import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.network.RelayClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * The UnreadMessageManager class manages the unread message counts for different chats.
 *
 * @author Zhongwei Zhang
 */
public class UnreadMessageManager implements IUnreadMessageManager {

    private final Map<String, Integer> unreadCounts = new HashMap<>();

    public UnreadMessageManager(List<Chat> chats) {
        if(chats == null) {
            return;
        }
        for (Chat chat : chats) {
            unreadCounts.put(chat.getChatId(), chat.getUnreadCounts());
        }

    }
    public UnreadMessageManager( ) {

    }



    public void incrementUnread(String chatId) {
        unreadCounts.put(chatId, unreadCounts.getOrDefault(chatId, 0) + 1);
    }


    public void clearUnread(String chatId, String userId) {
        RelayClient relayClient = new RelayClient();
        relayClient.clearUnread(chatId,userId);
        unreadCounts.put(chatId, 0);
    }

    public int getUnreadCount(String chatId) {
        if (chatId == null) {
            return 0;
        }
        return unreadCounts.getOrDefault(chatId, 0);
    }

    public int getTotalUnreadCount() {
        return unreadCounts.values().stream().mapToInt(Integer::intValue).sum();
    }

    public void detachView() {
        unreadCounts.clear();
    }

    @Override
    public void initializeUnreadCount(List<Chat> chatList) {
        if (chatList == null) {
            return;
        }
        for (Chat chat : chatList) {
            unreadCounts.put(chat.getChatId(), chat.getUnreadCounts());
        }
    }
}
