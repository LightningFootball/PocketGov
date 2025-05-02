package com.pocketgov.message.turn;

import java.util.List;

public class Conversation {
    private String conversationId;
    private List<String> participants;
    private Message lastMessage;
    private int unreadCount;
}
