package com.pocketgov.message.turn.model;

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
