package com.pocketgov.message.turn.util;

import com.pocketgov.message.turn.model.Chat;

import java.util.Base64;

/**
 * The ChatIdGenerator class provides a method to generate a unique chat ID
 *
 * @author Zhongwei Zhang @u7873779
 */


public class ChatIdGenerator {
    /**
     * Generates a unique chat ID by combining two user IDs in a consistent way.
     *
     * @param userId1 The first user ID.
     * @param userId2 The second user ID.
     * @return The encoded unique chat ID.
     * @throws IllegalArgumentException if either userId1 or userId2 is null.
     */
    public static String generateChatId(String userId1, String userId2) {
        if (userId1 == null || userId2 == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }
        String combinedIds = userId1.compareTo(userId2) < 0 ? userId1 + "_" + userId2 : userId2 + "_" + userId1;
        return encodeChatId(combinedIds);
    }

    /**
     * Decodes a given chat ID.
     *
     * @param chatId The encoded chat ID.
     * @return The decoded chat ID.
     * @throws IllegalArgumentException if chatId is null.
     */
    public static String decodeChatId(String chatId) {
        if (chatId == null) {
            throw new IllegalArgumentException("Chat ID cannot be null");
        }
        byte[] decodedBytes = Base64.getUrlDecoder().decode(chatId);
        return new String(decodedBytes);
    }

    /**
     * Encodes a given chat ID.
     *
     * @param chatId The chat ID to encode.
     * @return The encoded chat ID.
     * @throws IllegalArgumentException if chatId is null.
     */
    public static String encodeChatId(String chatId) {
        if (chatId == null) {
            throw new IllegalArgumentException("Chat ID cannot be null");
        }
        byte[] encodedBytes = chatId.getBytes();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(encodedBytes);
    }

    /**
     * Decodes the chat ID for a given Chat object and updates its properties.
     *
     * @param chat The Chat object whose chat ID needs to be decoded.
     * @throws IllegalArgumentException if chat is null.
     */
    public static void decodeChatIdForChat(Chat chat) {
        if (chat == null) {
            throw new IllegalArgumentException("Chat cannot be null");
        }
        String chatId = chat.getChatName();
        String decodedChatId = decodeChatId(chatId);
        chat.setChatName(decodedChatId);
        chat.setChatId(decodedChatId);
    }
}
