package com.pocketgov.message.turn.network;


import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.util.MessageToMapForFirebase;

import java.util.HashMap;
import java.util.Map;

public class RelayClient implements IRelayClient {
        private final DatabaseReference databaseReference;

        public RelayClient() {

            this.databaseReference = FirebaseDatabase.getInstance().getReference();
        }


        public void sendMessage(MessageDTO messageDTO) {
            DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
            String messageId = rootRef.child("messages").push().getKey();

            if (messageId != null) {



                Message message = new Message(
                        messageId,
                        messageDTO.getContent(),
                        messageDTO.getChatIds(),
                        messageDTO.getSenderId(),
                        messageDTO.getReceiverId(),
                        System.currentTimeMillis()

                );


                Map<String, Object> updates = new HashMap<>();
                updates.put("/messages/" + messageId, MessageToMapForFirebase.convertMessageToMap(message));
                updates.put("/chats/" + messageDTO.getChatIds() + "/" + messageId, true);
                updates.put("/user_inbox/" + message.getReceiverId() + "/" + messageId,
                    Map.of("chatId", message.getChatIds(), "timestamp", System.currentTimeMillis()));


                rootRef.updateChildren(updates)
                        .addOnSuccessListener(aVoid -> {

                            Log.d("Firebase", "Message sent successfully.");
                        })
                        .addOnFailureListener(e -> {

                            Log.e("Firebase", "Failed to send message.", e);
                        });

            } else {
                throw new IllegalStateException("Failed to generate a unique message ID.");
            }
        }



        public void listenToChanges(String path, ValueEventListener listener) {
            databaseReference.child(path).addValueEventListener(listener);//path is user_inbox.userId
        }


        public void removeListener(String path, ValueEventListener listener) {
            databaseReference.child(path).removeEventListener(listener);
        }
        public void clearInbox(String userId) {
            databaseReference.child("user_inbox").child(userId).removeValue()
                    .addOnSuccessListener(aVoid -> Log.d("Firebase", "Inbox cleared successfully."))
                    .addOnFailureListener(e -> Log.e("Firebase", "Failed to clear inbox.", e));
        }
    }

