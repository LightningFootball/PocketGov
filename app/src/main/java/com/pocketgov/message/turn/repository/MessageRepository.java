package com.pocketgov.message.turn.repository;

import android.app.Service;

import androidx.annotation.NonNull;

import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.network.IRelayClient;
import com.pocketgov.message.turn.network.RelayClient;
import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.google.firebase.database.DataSnapshot;
import com.pocketgov.message.turn.service.MessageReceiveService;

import java.util.ArrayList;
import java.util.List;

public class MessageRepository implements IMessageRepository {
    private final IRelayClient relayClient;
    private Service messageReceiveService;
    private final String loginUserId;
    //存本地或者发远程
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
    public void loadInitialMessages(String chatId, RepositoryCallback<List<Message>> callback) {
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
                callback.onSuccess(messages);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }

        });
    }

    @Override
    public void loadInitialChats(String userId, RepositoryCallback<List<Message>> callback) {

    }

    @Override
    public void onMessageReceived( RepositoryCallback<Message> callback) {
        relayClient.listenToChanges("user_inbox/" + callback, new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Message message = snapshot.getValue(Message.class);
                    if (message != null) {
                        callback.onSuccess(message);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public List<Message> loadInitialMessages(String chatId) {
            return null; // Logic to retrieve messages for a chat
    }


}
