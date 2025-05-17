package com.pocketgov.message.turn.util;

import com.pocketgov.message.turn.model.Message;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
/**
 * The IdEncodeAndDecode class provides methods to encode and decode IDs
 *
 * @author Zhongwei Zhang @u7873779
 */
public class IdEncodeAndDecode {
    /**
     * Encodes a given text into a Base64 URL-safe string without padding.
     *
     * @param text The text to encode.
     * @return The Base64 URL-safe encoded string.
     * @throws IllegalArgumentException if the input text is null.
     */
    public static String encode(String text) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(data);
        return encoded;
    }
    /**
     * Decodes a Base64 URL-safe encoded string back to its original text.
     *
     * @param encoded The Base64 URL-safe encoded string.
     * @return The decoded original text.
     * @throws IllegalArgumentException if the input encoded string is null.
     */
    public static String decode(String encoded) {
        int padding = (4 - (encoded.length() % 4)) % 4;
        String padded = encoded + "=".repeat(padding);

        byte[] data = Base64.getUrlDecoder().decode(padded);
        return new String(data, StandardCharsets.UTF_8);
    }

    /**
     * Encodes the sender and receiver IDs of a given message using Base64 URL-safe encoding.
     *
     * @param message The message whose IDs need to be encoded.
     * @throws IllegalArgumentException if the input message is null.
     */
    public static void encodeMessage(Message message) {
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null");
        }
        String receiveId = message.getReceiverId();
        String senderId = message.getSenderId();
        if (receiveId != null) {
            message.setReceiverId(IdEncodeAndDecode.encode(receiveId));
        }
        if (senderId != null) {
            message.setSenderId(IdEncodeAndDecode.encode(senderId));
        }
    }

    /**
     * Decodes the sender and receiver IDs of a given message from Base64 URL-safe encoding.
     *
     * @param message The message whose IDs need to be decoded.
     * @throws IllegalArgumentException if the input message is null.
     */
    public static void decodeMessage(Message message) {
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null");
        }
        String receiveId = message.getReceiverId();
        String senderId = message.getSenderId();
        if (receiveId != null) {
            message.setReceiverId(IdEncodeAndDecode.decode(receiveId));
        }
        if (senderId != null) {
            message.setSenderId(IdEncodeAndDecode.decode(senderId));
        }
    }
}
