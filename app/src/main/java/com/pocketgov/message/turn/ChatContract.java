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
        void showMessageList(List<Message> messages);// 更新整个聊天列表（加载历史记录）
        //  Update the entire chat list (load chat history)
        void showChatList(List<Chat> chats);// 更新整个聊天房间列表
        // Update the entire chat room list
        void updateChat(Chat chat);// 更新单个聊天房间（包含未读消息数、最后一条信息、最后一条时间戳、最后一个发送人）
        // Update a single chat room (includes unread message count, last message, last timestamp, last sender)
        void addMessage(Message message);// 在聊天中更新单条消息 / Update a single message in the chat
        UserState getUserState();// 获取当前用户状态（在聊天房间界面还是聊天界面，聊天的id是多少）
        // Get the current user state (whether in chat room view or chat view, and the chat ID)
        void showLoading();
        void hideLoading();
        void showError(String error);

    }

    interface MessagePresenter {
        void loadInitialMessages(String ChatId);// 加载聊天记录 / Load chat history
        void loadInitialChats();// 加载聊天房间列表 / Load the chat room list

        void sendMessage(MessageRequest message);


        void detachView();


    }

}
