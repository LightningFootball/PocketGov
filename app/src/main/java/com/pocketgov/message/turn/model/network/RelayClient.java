package com.pocketgov.message.turn.model.network;


import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.model.callback.ChatListCallback;
import com.pocketgov.message.turn.model.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.util.ChatIdGenerator;
import com.pocketgov.message.turn.util.IdEncodeAndDecode;
import com.pocketgov.message.turn.util.MessageToMapForFirebase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The RelayClient class implements the IRelayClient interface.
 * Provides methods for sending messages, listening to changes,
 * and retrieving chat and message data.
 *
 * @author Zhongwei Zhang @u7873779
 */
public class RelayClient implements IRelayClient {
        private final DatabaseReference databaseReference;

        public RelayClient() {

            this.databaseReference = FirebaseDatabase.getInstance().getReference();
        }
    /**
     * Sends a message to the Firebase database.
     * And updates the relevant nodes for the sender and receiver.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param messageDTO The message data transfer object containing message details.
     */

    public boolean sendMessage(MessageDTO messageDTO) {
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        Log.d("RelayClient", "Attempting to send message...");
        String messageId = rootRef.child("messages").push().getKey();
        Log.d("RelayClient", "Generated messageId: " + messageId);


        if (messageId != null) {
            // Create a new message object
            Message message = new Message(
                    messageId,
                    messageDTO.getContent(),
                    messageDTO.getChatIds(),
                    messageDTO.getSenderId(),
                    messageDTO.getReceiverId(),
                    System.currentTimeMillis()
            );
            IdEncodeAndDecode.encodeMessage(message);


            // Build a map of updates
            Map<String, Object> updates = new HashMap<>();
            updates.put("/messages/" + messageId, MessageToMapForFirebase.convertMessageToMap(message));
            updates.put("/chats/" + message.getChatId() + "/" + messageId, true);
            updates.put("/user_inbox/" + message.getReceiverId() + "/" + messageId,
                    MessageToMapForFirebase.convertMessageToMap(message));
            updates.put("/user_inbox/" + message.getSenderId() + "/" + messageId,
                    MessageToMapForFirebase.convertMessageToMap(message));
            updates.put("/user_chats/" + message.getReceiverId()  + "/" + messageDTO.getChatIds() + "/lastMessageTimestamp", System.currentTimeMillis());
            updates.put("/user_chats/" + message.getReceiverId() + "/" + messageDTO.getChatIds() + "/lastMessageContent", messageDTO.getContent());
            updates.put("/user_chats/" + message.getReceiverId() + "/" + messageDTO.getChatIds() + "/chatName", ChatIdGenerator.generateChatId(messageDTO.getSenderId(),messageDTO.getReceiverId()));
            updates.put("/user_chats/" + message.getReceiverId() + "/" + messageDTO.getChatIds() + "/unreadcount",
                    ServerValue.increment( 1));
            updates.put("/user_chats/" + message.getSenderId()  + "/" + messageDTO.getChatIds() + "/lastMessageTimestamp", System.currentTimeMillis());
            updates.put("/user_chats/" + message.getSenderId() + "/" + messageDTO.getChatIds() + "/lastMessageContent", messageDTO.getContent());
            updates.put("/user_chats/" + message.getSenderId() + "/" + messageDTO.getChatIds() + "/chatName", ChatIdGenerator.generateChatId(messageDTO.getSenderId(),messageDTO.getReceiverId()));
            updates.put("/user_chats/" + message.getSenderId() + "/" + messageDTO.getChatIds() + "/unreadcount",
                    ServerValue.increment( 0));


            // Update the Firebase database
            rootRef.updateChildren(updates, (databaseError, databaseReference) -> {
                if (databaseError == null) {
                    Log.d("Firebase", "Message sent successfully.");
                } else {
                    Log.e("Firebase", "Failed to send message.", databaseError.toException());
                }
            });

            return true;
        }
        return false;
    }


    /**
     * Listens for changes in the specified path in the Firebase database.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param path The path to listen for changes.
     * @param listener The listener to handle changes.
     */
    public void listenToChanges(String path, ValueEventListener listener) {
        databaseReference.child(path).addValueEventListener(listener);//path is user_inbox.userId
    }
    /**
     * Removes the specified listener from the Firebase database.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param path The path to remove the listener from.
     * @param listener The listener to remove.
     */

    public void removeListener(String path, ValueEventListener listener) {
        databaseReference.child(path).removeEventListener(listener);
    }
    /**
     * Retrieves messages by chat ID from the Firebase database.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param chatId The ID of the chat to retrieve messages for.
     * @param callback The callback to handle the retrieved messages or error.
     */

    @Override
    public void getMessagesByChatId(String chatId, MessageListCallback callback) {
        if(chatId == null || chatId.isEmpty()) {
            Log.e("RelayClient", "Chat ID is empty");
            callback.onError("Chat ID is empty");
            return;
        }

        Log.d("RelayClient", "Fetching messages for chatId: " + chatId);
        databaseReference.child("chats").child(chatId).get()
                .addOnCompleteListener(chatTask -> {
                    if (!chatTask.isSuccessful()) {
                        Log.e("RelayClient", "Failed to fetch chat: " + chatTask.getException().getMessage());
                        callback.onError(chatTask.getException().getMessage());
                        return;
                    }

                    DataSnapshot chatSnapshot = chatTask.getResult();
                    List<String> messageIds = new ArrayList<>();
                    for (DataSnapshot msgIdSnapshot : chatSnapshot.getChildren()) {
                        messageIds.add(msgIdSnapshot.getKey());
                    }

                    if (messageIds.isEmpty()) {
                        Log.d("RelayClient", "No messages found for chatId: " + chatId);
                        callback.onMessageListReceived(new ArrayList<>());
                        return;
                    }

                    Log.d("RelayClient", "Message IDs retrieved: " + messageIds);
                    List<Task<DataSnapshot>> messageTasks = new ArrayList<>();
                    for (String messageId : messageIds) {
                        Task<DataSnapshot> task = databaseReference.child("messages").child(messageId).get();
                        messageTasks.add(task);
                    }

                    Tasks.whenAll(messageTasks).addOnCompleteListener(allMessagesTask -> {
                        for (Task<DataSnapshot> task : messageTasks) {
                            if (!task.isSuccessful()) {
                                Log.e("RelayClient", "Failed to fetch message: " + task.getException().getMessage());
                                callback.onError(task.getException().getMessage());
                                return;
                            }
                        }

                        List<Message> messages = new ArrayList<>();
                        for (Task<DataSnapshot> task : messageTasks) {
                            DataSnapshot snapshot = task.getResult();
                            Message message = snapshot.getValue(Message.class);
                            if (message != null) {
                                message.setMessageId(snapshot.getKey());
                                messages.add(message);
                            }
                        }

                        Log.d("RelayClient", "Messages retrieved: " + messages);
                        Collections.sort(messages, (m1, m2) ->
                                Long.compare(m1.getTimestamp(), m2.getTimestamp()));
                        callback.onMessageListReceived(messages);
                    });
                });
    }

    /**
     * Retrieves chat information by user ID from the Firebase database.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param userId The ID of the user to retrieve chats for.
     * @param callback The callback to handle the retrieved chats or error.
     */

    @Override
    public void getChatsByUserId(String userId, ChatListCallback callback) {
        Log.d("RelayClient", "getChatsByUserId called with userId: " + userId);
        String userIdEncoded = IdEncodeAndDecode.encode(userId);
        Log.d("RelayClient", "Encoded userId: " + userIdEncoded);

        databaseReference.child("user_chats").child(userIdEncoded).get()

                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        Log.d("RelayClient", "Firebase task successful for userId: " + userId);
                        List<Chat> chatList = new ArrayList<>();
                        Log.d("RelayClient", "Number of chats retrieved: " + task.getResult().getChildrenCount());
                        for (DataSnapshot chatSnapshot : task.getResult().getChildren()) {
                            if (chatSnapshot.hasChild("lastMessageTimestamp") &&
                                    chatSnapshot.hasChild("lastMessageContent") &&
                                    chatSnapshot.hasChild("chatName") &&
                                    chatSnapshot.hasChild("unreadcount"))
                            {

                                Chat chat = chatSnapshot.getValue(Chat.class);
                                Log.d("RelayClient", "Chat retrieved: " + chat);

                                if (chat != null) {
                                    ChatIdGenerator.decodeChatIdForChat(chat);
                                    chatList.add(chat);
                                }
                            }
                        }
                        chatList.sort((c1, c2) -> Long.compare(c2.getLastMessageTimestamp(), c1.getLastMessageTimestamp()));
                        Log.d("RelayClient", "Chat list received: " + chatList);
                        callback.onChatListReceived(chatList);
                    } else {
                        String errorMessage = task.getException() != null ? task.getException().toString() : "Unknown error";
                        Log.e("RelayClient", "Error retrieving chats for userId: " + userId + ", Error: " + errorMessage);
                        callback.onError(errorMessage);
                    }
                });


    }
    /**
     * Clears the inbox for a specific user by removing all messages.
     *
     * @author Zhongwei Zhang @u7873779
     */
    public void clearInbox(String userId) {
            databaseReference.child("user_inbox").child(userId).removeValue()
                    .addOnSuccessListener(aVoid -> Log.d("Firebase", "Inbox cleared successfully."))
                    .addOnFailureListener(e -> Log.e("Firebase", "Failed to clear inbox.", e));
        }
    /**
     * Clears the unread message count for a specific chat and user.
     *
     * @author Zhongwei Zhang @u7873779
     */
    public void clearUnread(String chatId, String userId) {
        databaseReference.child("user_chats").child(userId).child(chatId).child("unreadcount").setValue(0L)
                .addOnSuccessListener(aVoid -> Log.d("Firebase", "Unread count cleared successfully."))
                .addOnFailureListener(e -> Log.e("Firebase", "Failed to clear unread count.", e));
    }
}

