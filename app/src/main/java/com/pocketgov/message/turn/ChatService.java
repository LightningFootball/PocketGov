package com.pocketgov.message.turn;

import java.util.List;

public interface ChatService {
    // region Message Sending
    /**
     * Send a message (supports text, images, files, etc.)
     * @param receiverId Receiver ID
     * @param content Message content (text or file URL)
     * @param type Message type (TEXT/IMAGE/FILE)
     * @return Whether the message was sent successfully
     */
    boolean sendMessage(String senderId, String receiverId, String content, MessageType type);

    // region Conversation Management
    /**
     * Listen for real-time conversation list changes
     * @param listener Data listener (add/update/delete)
     */
    void observeConversations(DataEventListener<List<Conversation>> listener);

    /**
     * Delete a conversation (retain message history)
     * @param conversationId Conversation ID
     */
    void deleteConversation(String conversationId);
    // endregion

    // region Message Status
    /**
     * Mark a conversation as read (update unread count)
     * @param conversationId Conversation ID
     */
    void markConversationRead(String conversationId);

    /**
     * Observe message delivery status (optional)
     * @param messageId Message ID
     * @param listener Status change listener
     */
    void observeMessageStatus(String messageId, DataEventListener<Message> listener);
    // endregion

    // region Utility Methods
    /**
     * Generate a conversation ID (for frontend preloading)
     * @param userA User A ID
     * @param userB User B ID
     * @return Standardized conversation ID
     */
    String generateConversationId(String userA, String userB);
    // endregion
}
