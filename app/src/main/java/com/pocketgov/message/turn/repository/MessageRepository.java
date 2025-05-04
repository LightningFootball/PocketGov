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
        this.messageReceiveService = new MessageReceiveService(loginUserId);
    }
    public boolean sendMessage(MessageDTO messageDTO) {
        relayClient.sendMessage(messageDTO);

        // Logic to send a message
        return true; // Assume message sent successfully
    }

    @Override
    public void loadInitialMessages(String chatId, MessageListCallback callback) {
        // Logic to load initial messages for a chat
        relayClient.listenToChanges("messages/" + chatId, new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Message> messages = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Message message = snapshot.getValue(Message.class);
                    if (message != null) {
                        messages.add(message);
                    }
                }
                callback.onMessageListReceived(messages);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    @Override
    public void loadInitialChats(String userId, ChatListCallback callback) {
        // Logic to load initial chats for a user
        relayClient.listenToChanges("user_chats/" + userId, new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Chat> chats = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Chat chat = snapshot.getValue(Chat.class);
                    if (chat != null) {
                        chats.add(chat);
                    }
                }
                callback.onChatListReceived(chats);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });

    }

    @Override
    public void onMessageReceived( MessageCallback callback) {
        relayClient.listenToChanges("user_inbox/" + callback, new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Message message = snapshot.getValue(Message.class);
                    if (message != null) {
                        callback.onMessageReceived(message);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    @Override
    public void detachView() {

    }


}
