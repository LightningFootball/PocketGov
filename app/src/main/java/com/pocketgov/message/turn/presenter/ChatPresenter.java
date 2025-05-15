package com.pocketgov.message.turn.presenter;


import android.util.Log;

import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.message.turn.ChatContract;
import com.pocketgov.message.turn.model.callback.ChatListCallback;
import com.pocketgov.message.turn.model.callback.MessageCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.model.MessageRequest;
import com.pocketgov.message.turn.model.UserState;
import com.pocketgov.message.turn.model.repository.IMessageRepository;
import com.pocketgov.message.turn.model.repository.MessageRepository;
import com.pocketgov.message.turn.util.ChatIdGenerator;
import com.pocketgov.message.turn.util.IdEncodeAndDecode;

import java.util.List;

/**
 * The ChatPresenter class implements the MessagePresenter interface
 * and handles the presentation logic
 *
 * @author Zhongwei Zhang @u7873779
 */
public class ChatPresenter implements ChatContract.MessagePresenter {
    private final IMessageRepository repository;

    private final String loginUserId;
    private ChatContract.MessageView view;

    private boolean isListening = false;

    /**
     * Constructor for ChatPresenter.
     * initializes the repository and view.
     * Authentication is abandoned, and should be removed in the future.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param authentication The authentication object for user authentication.
     * @param view The View layer of the chat.
     * @param loginUserId The ID of the currently logged-in user.
     */
    public ChatPresenter(Authentication authentication, ChatContract.MessageView view, String loginUserId) {
        this.loginUserId = loginUserId;
        this.repository = new MessageRepository(loginUserId);


        this.view = view;

    }
    /**
     * Constructor for ChatPresenter.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param view The View layer of the chat.
     * @param loginUserId The ID of the currently logged-in user.
     */
    public ChatPresenter( ChatContract.MessageView view, String loginUserId) {
        this.loginUserId = loginUserId;
        this.repository = new MessageRepository(loginUserId);


        this.view = view;

    }
    /**
     * Constructor for ChatPresenter.
     * This constructor is used for testing purposes.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param messageRepository The repository for handling messages.
     * @param view The View layer of the chat.
     * @param loginUserId The ID of the currently logged-in user.
     */
    public ChatPresenter( IMessageRepository messageRepository, ChatContract.MessageView view, String loginUserId) {
        this.loginUserId = loginUserId;
        this.repository = messageRepository;
//        this.userRepository = userRepository ;

        this.view = view;

    }


    /**
      * Initializes the presenter by starting to listen for incoming messages.
      * This method sets up the necessary listeners to handle real-time message updates.
     *
     * @author Zhongwei Zhang @u7873779
      */

    public void initialize() {
         startListeningForMessages();
     }
    /**
     * Loads the initial messages for a specific chat.
     *
     * @deprecated  This method is deprecated and should not be used.
     * @author Zhongwei Zhang @u7873779
     */
    @Override
    public void loadInitialMessages(String ChatId) {}

    /**
     * Loads the initial chat list for the user.
     *
     * @author Zhongwei Zhang @u7873779
     */
    @Override
    public void loadInitialChats() {
        repository.loadInitialChats(loginUserId, new ChatListCallback() {
            @Override
            public void onChatListReceived(List<Chat> chatList) {
                view.showChatList(chatList);


            }



            @Override
            public void onError(String error) {
                view.showError(error);

            }

            });



    }
    /**
     * Sends a message to a specific user using ChatId.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param message The message to be sent.
     */
    @Override
    public void sendMessage(MessageRequest message) {
        if (message.getReceiverId() == null || message.getReceiverId().isEmpty()) {
            view.showError("Receiver ID is empty");
            return;
        }
//        if (!userRepository.doesUserExist(message.getReceiverId())) {
//            view.showError("User does not exist");
//            return;
//
//        }
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setSenderId(loginUserId);
        messageDTO.setChatIds(
                ChatIdGenerator.encodeChatId(message.getChatIds())

        );
        messageDTO.setReceiverId(message.getReceiverId());
        messageDTO.setContent(message.getContent());

        view.showLoading();
        if(repository.sendMessage(messageDTO)) {
            view.hideLoading();
//            view.addMessage(new Message(null, message.getContent(), message.getChatId(), loginUserId, message.getReceiverId(),System.currentTimeMillis()));
        }
        else {
            view.hideLoading();
            view.showError("Failed to send message");
        }



    }
    /**
     * Starts listening for incoming messages.
     *
     * @author Zhongwei Zhang @u7873779
     */
    public void startListeningForMessages() {
        isListening = true;
        repository.onMessageReceived(new MessageCallback() {
            @Override
            public void onMessageReceived(Message message) {
                Log.d("ChatPresenter", "Message received: " + message.getContent());
                if (!isListening) return;
                UserState userState = view.getUserState();
                Log.d("ChatPresenter", "UserState: " + userState);
                if (userState == UserState.Messageview) {
                    handleMessageViewState(message, userState);
                } else if (userState == UserState.Chatview) {
                    handleChatViewState(message);
                }
            }

            @Override
            public void onError(String error) {
                if (!isListening) return;
                view.showError(error);
            }
        });
    }

    /**
     * Handles the message receiving logic when the user is in the message view.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param message The received message.
     * @param userState Check the current user state to decide which way to update.
     */
    private void handleMessageViewState(Message message, UserState userState) {
//        IdEncodeAndDecode.decodeMessage(message);
//        view.addMessage(message);
        Log.d("ChatPresenter", "Message received in MessageViewState: " + message.getChatId()+" "+userState.getChatId());
            if( userState.getChatId() != null) {
                Log.d("ChatPresenter", "Message received in MessageViewState: " + message.getChatId()+" "+IdEncodeAndDecode.encode(userState.getChatId()));
                if (message.getChatId().equals(IdEncodeAndDecode.encode(userState.getChatId()) ) ) {
                    view.addMessage(message);
                }
            }




    }
    /**
     * Handles the message receiving logic when the user is in the chat view.
     *
     * @author Zhongwei Zhang @u7873779
     *
     * @param message The received message.
     */
    private void handleChatViewState(Message message) {

        view.updateChat(new Chat(
                ChatIdGenerator.decodeChatId( message.getChatId()),
                message.getTimestamp(),
                message.getContent(),
                ChatIdGenerator.decodeChatId( message.getChatId()),
                0

        ));
    }


    /**
     * This method is called when the view is no longer needed.
     * And cleans up the resources.
     *
     * @author Zhongwei Zhang @u7873779
     */
    @Override
    public void detachView() {
        isListening = false;
        this.view = null;
        this.repository.detachView();



    }


}

