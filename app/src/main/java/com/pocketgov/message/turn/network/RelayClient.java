package com.pocketgov.message.turn.network;


import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.util.IdEncodeAndDecode;
import com.pocketgov.message.turn.util.MessageToMapForFirebase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
/**
 * The RelayClient class implements the IRelayClient interface.
 * Provides methods for sending messages, listening to changes,
 * and retrieving chat and message data.
 *
 * @author Zhongwei Zhang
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
     * @author Zhongwei Zhang
     */
    public boolean sendMessage(MessageDTO messageDTO) {
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        String messageId = rootRef.child("messages").push().getKey();

        if (messageId != null) {
            // 创建消息对象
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

            // 构建更新数据的 Map
            // Build a map of updates
            Map<String, Object> updates = new HashMap<>();
            updates.put("/messages/" + messageId, MessageToMapForFirebase.convertMessageToMap(message));
            updates.put("/chats/" + IdEncodeAndDecode.encode(message.getReceiverId()) + "/" + messageId, true);
            updates.put("/user_inbox/" + message.getReceiverId() + "/" + messageId,
                    Map.of("chatId", message.getChatIds(), "timestamp", System.currentTimeMillis()));
            updates.put("/user_chats/" + message.getReceiverId()  + "/" + messageDTO.getChatIds() + "/lastMessageTimestamp", System.currentTimeMillis());
            updates.put("/user_chats/" + message.getReceiverId() + "/" + messageDTO.getChatIds() + "/lastMessageContent", messageDTO.getContent());
            updates.put("/user_chats/" + message.getReceiverId() + "/" + messageDTO.getChatIds() + "/lastMessageSenderId", messageDTO.getSenderId());
//            updates.put("/user_chats/" + message.getReceiverId() + "/" + messageDTO.getChatIds() + "/unreadcount",
//                    ServerValue.increment((long) 1));

            // 更新 Firebase 数据库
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
     * @author Zhongwei Zhang
     */
    public void listenToChanges(String path, ValueEventListener listener) {
        databaseReference.child(path).addValueEventListener(listener);//path is user_inbox.userId
    }
    /**
     * Removes the specified listener from the Firebase database.
     *
     * @author Zhongwei Zhang
     */

    public void removeListener(String path, ValueEventListener listener) {
        databaseReference.child(path).removeEventListener(listener);
    }
    /**
     * Retrieves messages by chat ID from the Firebase database.
     *
     * @author Zhongwei Zhang
     */
    @Override
    public void getMessagesByChatId(String chatId, MessageListCallback callback) {
        // 获取聊天室下的所有messageID
        // Get all message IDs under the chat room
        databaseReference.child("chats").child(chatId).addListenerForSingleValueEvent(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot chatSnapshot) {
                        // 存储messageID的临时集合
                        // Temporary collection to store message IDs
                        List<String> messageIds = new ArrayList<>();

                        // 遍历聊天节点下的所有messageID键
                        // Iterate through all message ID keys under the chat node
                        for (DataSnapshot msgIdSnapshot : chatSnapshot.getChildren()) {
                            messageIds.add(msgIdSnapshot.getKey());
                        }

                        // 如果没有消息直接返回空列表
                        // If there are no messages, return an empty list
                        if (messageIds.isEmpty()) {
                            callback.onMessageListReceived(new ArrayList<>());

                        }

                        // 根据messageID集合获取完整消息内容
                        // Get the complete message content based on the message ID collection
                        List<Message> messages = new ArrayList<>();
                        AtomicInteger counter = new AtomicInteger(messageIds.size());
                        Object lock = new Object();

                        for (String messageId : messageIds) {
                            databaseReference.child("messages").child(messageId)
                                    .addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot messageSnapshot) {
                                            Message message = messageSnapshot.getValue(Message.class);
                                            if (message != null) {
                                                // 保证线程安全地添加消息
                                                // Ensure thread-safe addition of messages
                                                synchronized (lock) {
                                                    message.setMessageId(messageId);
                                                    messages.add(message);
                                                }
                                            }

                                            // 当所有请求都完成时
                                            // When all requests are completed
                                            if (counter.decrementAndGet() == 0) {
                                                // 按时间排序（假设消息类有时间字段）
                                                // Sort by time (assuming the message class has a time field)
                                                Collections.sort(messages, (m1, m2) ->
                                                        Long.compare(m1.getTimestamp(), m2.getTimestamp()));
                                                callback.onMessageListReceived(messages);
                                            }
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError error) {
                                            // 任意一个请求失败立即终止
                                            // Terminate immediately if any request fails
                                            callback.onError(error.toString());
                                        }
                                    });
                        }
                    }



                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onError(error.toString());
                    }
                });
    }
    /**
     * Retrieves chat information by user ID from the Firebase database.
     *
     * @author Zhongwei Zhang
     */

    @Override
    public void getChatsByUserId(String userId, ChatListCallback callback) {
        databaseReference.child("user_chats").child(IdEncodeAndDecode.encode(userId)).addListenerForSingleValueEvent(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Chat> chatList = new ArrayList<>();
                        for (DataSnapshot chatSnapshot : snapshot.getChildren()) {
                            // 验证规则
                            // Validation rules
                            if (chatSnapshot.hasChild("lastMessageTimestamp") &&
                                chatSnapshot.hasChild("lastMessageContent") &&
                                chatSnapshot.hasChild("lastMessageSenderId") &&
                                chatSnapshot.hasChild("unreadcount")) {

                                Chat chat = chatSnapshot.getValue(Chat.class);
                                if (chat != null) {
                                    chatList.add(chat);
                                }
                            }
                        }

                        chatList.sort((c1, c2) -> Long.compare(c2.getLastMessageTimestamp(), c1.getLastMessageTimestamp()));
                        callback.onChatListReceived(chatList);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onError(error.toString());
                    }
                });
    }
    /**
     * Clears the inbox for a specific user by removing all messages.
     *
     * @author Zhongwei Zhang
     */
    public void clearInbox(String userId) {
            databaseReference.child("user_inbox").child(userId).removeValue()
                    .addOnSuccessListener(aVoid -> Log.d("Firebase", "Inbox cleared successfully."))
                    .addOnFailureListener(e -> Log.e("Firebase", "Failed to clear inbox.", e));
        }
    /**
     * Clears the unread message count for a specific chat and user.
     *
     * @author Zhongwei Zhang
     */
    public void clearUnread(String chatId, String userId) {
        databaseReference.child("user_chats").child(userId).child(chatId).child("unreadcount").setValue(0L)
                .addOnSuccessListener(aVoid -> Log.d("Firebase", "Unread count cleared successfully."))
                .addOnFailureListener(e -> Log.e("Firebase", "Failed to clear unread count.", e));
    }
}

