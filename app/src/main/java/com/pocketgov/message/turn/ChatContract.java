package com.pocketgov.message.turn;

import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageRequest;
import com.pocketgov.message.turn.model.UserState;

import java.util.List;

public interface ChatContract {
    interface MessageView {
        void showMessageList(List<Message> messages);
        void showChatList(List<Chat> chats);
        void updateChat(Chat chat);
        void addMessage(Message message);
        void showLoading();
        void hideLoading();
        void showError(String error);

    }

    interface MessagePresenter {
        void loadInitialMessages(String receiverId);
        void loadInitialChats(String userId);

        void sendMessage(MessageRequest message);

        void onMessageReceived();
        void detachView();
        void changeUserState(UserState userState);

    }

}
