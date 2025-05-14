package com.pocketgov.message.turn.util;

import com.pocketgov.message.turn.model.Chat;

import java.util.Base64;

/**
 * The ChatIdGenerator class provides a method to generate a unique chat ID
 *
 * @author Zhongwei Zhang @u7873779
 */
public class ChatIdGenerator {
    public static String generateChatId(String userId1, String userId2) {
        // Combine the user IDs in a consistent way
        if (userId1 == null || userId2 == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }
    String combinedIds = userId1.compareTo(userId2) < 0 ? userId1 +"_"+ userId2 : userId2 +"_"+ userId1;
    // Generate a hash of the combined IDs
        return encodeChatId(combinedIds);
    }
    public static String decodeChatId(String chatId) {
        if(chatId == null) {
            throw new IllegalArgumentException("Chat ID cannot be null");
        }
        // Decode the chat ID
        byte[] decodedBytes = Base64.getUrlDecoder().decode(chatId);
        return new String(decodedBytes);
    }
    public static String encodeChatId(String chatId) {
        if(chatId == null) {
            throw new IllegalArgumentException("Chat ID cannot be null");
        }
        // Encode the chat ID
        byte[] encodedBytes = chatId.getBytes();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(encodedBytes);
    }
    public static void decodeChatIdForChat(Chat chat) {
        if(chat == null) {
            throw new IllegalArgumentException("Chat cannot be null");
        }
        String chatId = chat.getChatName();
        String decodedChatId = decodeChatId(chatId);
        chat.setChatName(decodedChatId);
        chat.setChatId(decodedChatId);
    }
}
