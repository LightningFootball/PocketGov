package com.pocketgov.message.turn.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.Firebase;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.network.IRelayClient;
import com.pocketgov.message.turn.network.RelayClient;
import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.pocketgov.message.turn.util.IdEncodeAndDecode;

import java.util.HashMap;
import java.util.Map;
/**
 * The MessageReceiveService class handles the message receiving logic.
 * It listens for new messages in the Firebase Realtime Database
 *
 * @author Zhongwei Zhang @u7873779
 */
public class MessageReceiveService implements IMessageReceiveService {
    private final Map<String, ValueEventListener> listeners = new HashMap<>();
    private String loginUserId;
    private MessageCallback messageCallback;

    private ChildEventListener dataChangeListener;
    private DatabaseReference nodeReference;

    public MessageReceiveService(String loginUserId, MessageCallback messageCallback) {
        this.loginUserId = IdEncodeAndDecode.encode(loginUserId);
        this.messageCallback = messageCallback;
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        nodeReference = database.getReference("user_inbox/" + this.loginUserId);

        startListening();
    }
    public MessageReceiveService(){}

    @Override
    public IMessageReceiveService create(String chatId, MessageCallback messageCallback) {
            return new MessageReceiveService(chatId, messageCallback);
    }

    public void startListening(){
        if (dataChangeListener != null) {
            nodeReference.removeEventListener(dataChangeListener);
        }
        Log.d("MessageReceiveService", "Listening to path: " + "user_inbox/" + this.loginUserId);
        dataChangeListener = new ChildEventListener(){
            @Override
            public void onChildAdded(DataSnapshot snapshot, String previousChildName) {
//                for (DataSnapshot child : snapshot.getChildren()) {
//
//                }
                Log.d("MessageReceiveService", "onChildAdded: " + snapshot.getKey());
                Message message = snapshot.getValue(Message.class);


                if(message!=null){
                    message.setChatId((String) snapshot.child("chatId").getValue());

                    if (message.getContent() != null) {
                        Log.d("MessageReceiveService", "onChildAdded: " + message.getContent());
                        handleMessage(message);
                    }
                }

            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {

            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {

            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {

            }

            @Override
            public void onCancelled(DatabaseError error) {
                handleError(error);
            }
        };
        nodeReference.addChildEventListener(dataChangeListener);
        Log.d("MessageReceiveService", "Listening to path: " + "user_inbox/" + this.loginUserId);
    }


    private void handleMessage(Message message) {
        IdEncodeAndDecode.decodeMessage(message);
        messageCallback.onMessageReceived(message);


    }

    private void handleError(DatabaseError error) {
        messageCallback.onError(error.getMessage());

    }
        public void onDestroy() {
            if (dataChangeListener != null) {
                nodeReference.removeEventListener(dataChangeListener);
                dataChangeListener = null;
            }
            if (messageCallback != null) {
                messageCallback = null;
            }
        }
}