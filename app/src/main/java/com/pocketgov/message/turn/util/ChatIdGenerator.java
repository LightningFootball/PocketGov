package com.pocketgov.message.turn.util;
/**
 * The ChatIdGenerator class provides a method to generate a unique chat ID
 *
 * @author Zhongwei Zhang
 */
public class ChatIdGenerator {
public static String generateChatId(String userId1, String userId2) {
    // Combine the user IDs in a consistent way
    String combinedIds = userId1.compareTo(userId2) < 0 ? userId1 + userId2 : userId2 + userId1;

    // Generate a hash of the combined IDs
    return Integer.toHexString(combinedIds.hashCode());
}
}
