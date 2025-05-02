package com.pocketgov.message.turn;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class FirebaseChatService implements ChatService {
//    private final Map<DataEventListener<?>, ValueEventListener> activeListeners = new HashMap<>();
    private DatabaseReference rootRef;
    private DatabaseReference conversationsRef;
    private DatabaseReference usersRef;
    public FirebaseChatService() {
        // Initialize Firebase Database
        this.rootRef = FirebaseDatabase.getInstance().getReference();
        this.conversationsRef = rootRef.child("conversations");
        this.usersRef = rootRef.child("user_conversations");

    }
    @Override
    public boolean sendMessage(String senderId, String receiverId, String content, MessageType type) {
        String conversationId = generateConversationId(senderId, receiverId);
        Message message = new Message(conversationId, senderId, receiverId, content, System.currentTimeMillis(), type);
        String messageId = rootRef.child("conversations").child(conversationId).child("messages").push().getKey();
        if (messageId == null) {
            return false;
        }
        return true;




    }

    @Override
    public void observeConversations(DataEventListener<List<Conversation>> listener) {

    }

    @Override
    public void deleteConversation(String conversationId) {

    }

    @Override
    public void markConversationRead(String conversationId) {

    }

    @Override
    public void observeMessageStatus(String messageId, DataEventListener<Message> listener) {

    }

    @Override
    public String generateConversationId(String userA, String userB) {

        return userA + "_" + userB;
    }


}