package com.pocketgov.message.turn.repository;

import com.pocketgov.message.turn.network.RelayClient;

public class ChatRepository implements IChatRepository {
    @Override
    public String getChatName(String chatId) {
        RelayClient relayClient = new RelayClient();

        return "";
    }
}
