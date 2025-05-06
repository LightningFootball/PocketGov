package com.pocketgov.message.turn.repository;

import android.app.Service;

import androidx.annotation.NonNull;

import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.network.IRelayClient;
import com.pocketgov.message.turn.network.RelayClient;
import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.google.firebase.database.DataSnapshot;
import com.pocketgov.message.turn.service.MessageReceiveService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MessageRepository implements IMessageRepository {
    private final IRelayClient relayClient;
    private Service messageReceiveService;
    private final String loginUserId;

    public MessageRepository( String loginUserId) {
        this.loginUserId = loginUserId;
        this.relayClient = new RelayClient();

    }
    public boolean sendMessage(MessageDTO messageDTO) {
        relayClient.sendMessage(messageDTO);

        // Logic to send a message
        return true; // Assume message sent successfully
    }

    @Override
    public void loadInitialMessages(String chatId, MessageListCallback callback) {

    relayClient.getMessagesByChatId ( chatId,new MessageListCallback()  {
    @Override
    public void onMessageListReceived(List<Message> messageList) {
        List<Message> messages = new ArrayList<>(messageList);
        callback.onMessageListReceived(messages);

    }

    @Override
    public void onError(String error) {
        callback.onError(error);
    }
});
    }

    @Override
    public void loadInitialChats(String userId, ChatListCallback callback) {
        // Logic to load initial chats for a user
        relayClient.getChatsByUserId(userId,new  ChatListCallback() {
            @Override
            public void onChatListReceived(List<Chat> chatList) {
                List<Chat> chats = new ArrayList<>(chatList);
                callback.onChatListReceived(chats);
            }
            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });

    }

    @Override
    public void onMessageReceived( MessageCallback callback) {
        messageReceiveService= new MessageReceiveService(loginUserId, new MessageCallback() {
            @Override
            public void onMessageReceived(Message message) {
                callback.onMessageReceived(message);
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });



    }

    @Override
    public void detachView() {
        if (messageReceiveService != null) {
            messageReceiveService.stopSelf();
            messageReceiveService = null;
        }


    }


}
