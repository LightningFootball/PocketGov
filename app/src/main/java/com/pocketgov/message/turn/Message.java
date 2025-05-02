package com.pocketgov.message.turn;

import java.util.HashMap;
import java.util.Map;

public class Message {
    private String messageId;    // Unique message ID (Firebase push key)
    private String senderId;     // Sender ID
    private String receiverId;   // Receiver ID
    private String content;      // Message content
    private long timestamp;      // Timestamp (Firebase ServerValue.TIMESTAMP)
    private MessageType type;         // Message type (text/image)
    public Message(String messageId, String senderId, String receiverId, String content, long timestamp, MessageType type) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = timestamp;
        this.type = type;
    }
    public String getMessageId() {
        return messageId;
    }
    public String getSenderId() {
        return senderId;
    }
    public String getReceiverId() {
        return receiverId;
    }
    public String getContent() {
        return content;
        }
    public long getTimestamp() {
        return timestamp;
    }
    public MessageType getType() {
        return type;
    }
    public Map<String, Object> toMap() {
                Map<String, Object> map = new HashMap<>();
                map.put("messageId", messageId);
                map.put("senderId", senderId);
                map.put("receiverId", receiverId);
                map.put("content", content);
                map.put("timestamp", timestamp);
                map.put("type", type != null ? type : null);
                return map;
            }
        }


