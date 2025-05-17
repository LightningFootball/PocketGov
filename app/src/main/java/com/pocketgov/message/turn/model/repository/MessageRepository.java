package com.pocketgov.message.turn.model.repository;

import com.pocketgov.message.turn.model.callback.ChatListCallback;
import com.pocketgov.message.turn.model.callback.MessageCallback;
import com.pocketgov.message.turn.model.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.model.network.IRelayClient;
import com.pocketgov.message.turn.model.network.RelayClient;
import com.pocketgov.message.turn.model.network.IMessageReceiveService;
import com.pocketgov.message.turn.model.network.MessageReceiveService;

import java.util.ArrayList;
import java.util.List;

/**
 * The MessageRepository class implements the IMessageRepository interface
 * and handles the message sending and receiving logic.
 *
 * @author Zhongwei Zhang @u7873779
 */
public class MessageRepository implements IMessageRepository {
    private final IRelayClient relayClient;
    private IMessageReceiveService messageReceiveService = new MessageReceiveService();
    private final String loginUserId;
    /**
     * Constructor for MessageRepository.
     * MessageRepository must know the login user ID to send messages.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param loginUserId The ID of the logged-in user.
     */
    public MessageRepository( String loginUserId) {
        this.loginUserId = loginUserId;
        this.relayClient = new RelayClient();

    }
    /**
     * Constructor for MessageRepository with RelayClient and MessageReceiveService.
     * This constructor is used for testing purposes.
     *
     * @author Zhongwei Zhang @u7873779
     */
    public MessageRepository(IRelayClient relayClient, String loginUserId,IMessageReceiveService messageReceiveService) {
        this.relayClient = relayClient;
        this.loginUserId = loginUserId;
        this.messageReceiveService = messageReceiveService;
    }
    /**
     * Sends a message using the RelayClient.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param messageDTO The message to be sent.
     */
    public boolean sendMessage(MessageDTO messageDTO) {
        return relayClient.sendMessage(messageDTO);
    }
    /**
     * Loads initial messages for a given chat ID.
     * This method retrieves the messages from the RelayClient and passes them to the callback.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param chatId The ID of the chat for which to load messages.
     * @param callback The callback to handle the loaded messages.
     */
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
    /**
     * Loads initial chats for a given user ID.
     * This method retrieves the chats from the RelayClient and passes them to the callback.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param userId The ID of the user for whom to load chats.
     * @param callback The callback to handle the loaded chats.
     */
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
    /**
     * Listens for incoming messages using the MessageReceiveService.
     * This method sets up a callback to handle received messages.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param callback The callback to handle received messages.
     */
    @Override
    public void onMessageReceived( MessageCallback callback) {

        messageReceiveService= messageReceiveService.create(loginUserId, new MessageCallback() {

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
    /**
     * Cleans up resources and stops the MessageReceiveService.
     *
     * @author Zhongwei Zhang @u7873779
     */

    @Override
    public void detachView() {
        if (messageReceiveService != null) {
            messageReceiveService.onDestroy();
            messageReceiveService.onDestroy();
            messageReceiveService = null;
        }



    }


}
