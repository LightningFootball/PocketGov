package com.pocketgov.message.turn.repository;

import com.pocketgov.message.turn.network.RelayClient;
/**
 * The ChatRepository class is responsible for managing chat-related data and operations.
 * Now it only provides the method to get the chat name.
 *
 * @author Zhongwei Zhang
 */
public class ChatRepository implements IChatRepository {
    @Override
    public String getChatName(String chatId) {
        RelayClient relayClient = new RelayClient();

        return "";
    }
}
