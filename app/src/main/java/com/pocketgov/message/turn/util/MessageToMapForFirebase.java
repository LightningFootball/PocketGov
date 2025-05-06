package com.pocketgov.message.turn.util;

import com.pocketgov.message.turn.model.Message;

import java.util.HashMap;
import java.util.Map;
/**
 * The MessageToMapForFirebase class provides a method to convert a Message object
 *
 * @author Zhongwei Zhang
 */
public class MessageToMapForFirebase {
    public static Map<String, Object> convertMessageToMap(Message message) {
        Map<String, Object> messageMap = new HashMap<>();
        messageMap.put("content", message.getContent());
        messageMap.put("chatId", message.getChatIds());
        messageMap.put("senderId", message.getSenderId());
        messageMap.put("timestamp", message.getTimestamp());
        return messageMap;
    }
}
