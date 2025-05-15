package com.pocketgov.message.turn.model;
/**
 * The UserState enum represents the state of a user in the chat application.
 * It can be either in a chat view or a message view.
 * If the user is in the message view, it holds the chat ID of the current chat.
 *
 * @author Zhongwei Zhang @u7873779
 */
public enum UserState {
    Chatview(null),
    Messageview(null);

    private String chatId;

    UserState(String chatId) {
        this.chatId = chatId;
    }

    public String getChatId() {
        if (this == Messageview) {
            return chatId;
        }
        return null;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }
}
