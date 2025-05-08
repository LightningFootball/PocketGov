package com.pocketgov.message.turn.util;

import com.pocketgov.message.turn.model.Message;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class IdEncodeAndDecode {
    public static String encode(String text) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(data);
        return encoded;
    }
    public static String decode(String encoded) {

        int padding = (4 - (encoded.length() % 4)) % 4;
        String padded = encoded + "=".repeat(padding);

        byte[] data = Base64.getUrlDecoder().decode(padded);
        return new String(data, StandardCharsets.UTF_8);
    }
    public static void encodeMessage(Message message) {
        String receiveId = message.getReceiverId();
        String senderId = message.getSenderId();
        message.setReceiverId(IdEncodeAndDecode.encode(receiveId));
        message.setSenderId(IdEncodeAndDecode.encode(senderId));

    }
    public static void decodeMessage(Message message) {
        String receiveId = message.getReceiverId();
        String senderId = message.getSenderId();
        message.setReceiverId(IdEncodeAndDecode.decode(receiveId));
        message.setSenderId(IdEncodeAndDecode.decode(senderId));
    }
}
