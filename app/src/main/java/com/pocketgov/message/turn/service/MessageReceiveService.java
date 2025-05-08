package com.pocketgov.message.turn.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.network.IRelayClient;
import com.pocketgov.message.turn.network.RelayClient;
import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.pocketgov.message.turn.util.IdEncodeAndDecode;

import java.util.HashMap;
import java.util.Map;

public class MessageReceiveService extends Service {
    private final Map<String, ValueEventListener> listeners = new HashMap<>();
    private final String loginUserId;
    private MessageCallback messageCallback;






    public MessageReceiveService(String loginUserId, MessageCallback messageCallback) {
        this.loginUserId = loginUserId;
        this.messageCallback = messageCallback;


    }

    @Override
    public void onCreate() {
        super.onCreate();
        String userInboxPath = "user_inbox/" + loginUserId;
        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                for (DataSnapshot child : snapshot.getChildren()) {
                    Message message = child.getValue(Message.class);
                    if (message != null) {
                        handleMessage(message);
                    }
                }

            }

            @Override
            public void onCancelled(DatabaseError error) {
                handleError(error);
            }
        };

        IRelayClient relayClient = new RelayClient();
        relayClient.listenToChanges(userInboxPath, listener);
        listeners.put(userInboxPath, listener);
    }

    private void handleMessage(Message message) {
        IdEncodeAndDecode.decodeMessage(message);
        messageCallback.onMessageReceived(message);


    }

    private void handleError(DatabaseError error) {
        messageCallback.onError(error.getMessage());

    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        RelayClient relayClient = new RelayClient();
        for (Map.Entry<String, ValueEventListener> entry : listeners.entrySet()) {
            relayClient.removeListener(entry.getKey(), entry.getValue());
        }
        listeners.clear();
        if (messageCallback != null) {
            messageCallback = null;
        }
    }
}