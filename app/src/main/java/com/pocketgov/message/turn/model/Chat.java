package com.pocketgov.message.turn.model;

import java.util.List;
import java.util.Map;

public class Chat {
    private String chatIds;
    private List<String> participantsIDs;
    private long lastMessageTimestamp;
    private String lastMessageContent;
    private String lastMessageSenderId;
    private int unreadCounts;
}
