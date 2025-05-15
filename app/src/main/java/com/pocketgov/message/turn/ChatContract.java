package com.pocketgov.message.turn;

import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageRequest;
import com.pocketgov.message.turn.model.UserState;

import java.util.List;
/**
 * The ChatContract interface defines the contract between the View and Presenter
 *
 * @author Zhongwei Zhang @u7873779
 */
public interface ChatContract {
    interface MessageView {
        void showMessageList(List<Message> messages);
        //  Update the entire chat list (load chat history)
        void showChatList(List<Chat> chats);
        // Update the entire chat room list
        void updateChat(Chat chat);
        // Update a single chat room (includes unread message count, last message, last timestamp, last sender)
        void addMessage(Message message);// Update a single message in the chat
        UserState getUserState();
        // Get the current user state (whether in chat room view or chat view, and the chat ID)
        void showLoading();
        void hideLoading();
        void showError(String error);

    }

    interface MessagePresenter {
        void loadInitialMessages(String ChatId);// Load chat history
        void loadInitialChats();// Load the chat room list

        void sendMessage(MessageRequest message);


        void detachView();


    }

}
