package com.pocketgov.message.turn.presenter;


import android.util.Log;

import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.message.turn.ChatContract;
import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.callback.MessageListCallback;
import com.pocketgov.message.turn.manager.IUnreadMessageManager;
import com.pocketgov.message.turn.manager.UnreadMessageManager;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.model.MessageRequest;
import com.pocketgov.message.turn.model.UserState;
import com.pocketgov.message.turn.repository.IMessageRepository;
import com.pocketgov.message.turn.repository.IUserRepository;
import com.pocketgov.message.turn.repository.MessageRepository;
import com.pocketgov.message.turn.util.ChatIdGenerator;
import com.pocketgov.message.turn.util.IdEncodeAndDecode;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
/**
 * The ChatPresenter class implements the MessagePresenter interface
 * and handles the presentation logic
 *
 * @author Zhongwei Zhang
 */
public class ChatPresenter implements ChatContract.MessagePresenter {
    private final IMessageRepository repository;
//    private final IUserRepository userRepository;
    private final String loginUserId;
    private ChatContract.MessageView view;
    private IUnreadMessageManager unreadMessageManager;
    private boolean isListening = false;

    /**
     * Constructor for ChatPresenter.
     * Authenticates the user by User repository and initializes the repository and view.
     *
     * @author Zhongwei Zhang
     */
    public ChatPresenter(Authentication authentication, ChatContract.MessageView view, String loginUserId) {
        this.loginUserId = loginUserId;
        this.repository = new MessageRepository(loginUserId);
//        this.userRepository = new UserRepository(authentication) ;

        this.view = view;

    }
    public ChatPresenter( ChatContract.MessageView view, String loginUserId) {
        this.loginUserId = loginUserId;
        this.repository = new MessageRepository(loginUserId);
//        this.userRepository = new UserRepository(authentication) ;

        this.view = view;

    }
    public ChatPresenter(IUserRepository userRepository, IMessageRepository messageRepository, ChatContract.MessageView view, String loginUserId) {
        this.loginUserId = loginUserId;
        this.repository = new MessageRepository(loginUserId);
//        this.userRepository = userRepository ;

        this.view = view;

    }

    /**
     * Constructor for ChatPresenter.
     * Initializes the repository and view.
     *
     * @author Zhongwei Zhang
     */
    public ChatPresenter(IUserRepository userRepository, IMessageRepository messageRepository, ChatContract.MessageView view, String loginUserId, IUnreadMessageManager unreadMessageManager) {
        this.loginUserId = loginUserId;
        this.repository = messageRepository;
//        this.userRepository = userRepository ;
        this.unreadMessageManager = unreadMessageManager;
        this.view = view;
        this.unreadMessageManager= new UnreadMessageManager();

    }
    /**
      * Initializes the presenter by starting to listen for incoming messages.
      * This method sets up the necessary listeners to handle real-time message updates.
     *
     * @author Zhongwei Zhang
      */

    public void initialize() {
         startListeningForMessages();
     }
    /**
     * Loads the initial messages for a specific chat.
     *
     * @author Zhongwei Zhang
     */
    @Override
    public void loadInitialMessages(String ChatId) {
//        repository.loadInitialMessages(ChatId, new MessageListCallback() {
//            @Override
//            public void onMessageListReceived(List<Message> messageList) {
//                List<Message> messages = new ArrayList<>();
//                for (Message message : messageList) {
//                    IdEncodeAndDecode.decodeMessage(message);
//                    messages.add(message);
//                }
//
//                view.showMessageList(messages);
////                unreadMessageManager.clearUnread(ChatId, loginUserId);
//
//
//            }
//
//            @Override
//            public void onError(String error) {
//                view.showError(error);
//            }
//        } );


    }
    /**
     * Loads the initial chat list for the user.
     *
     * @author Zhongwei Zhang
     */
    @Override
    public void loadInitialChats() {
        repository.loadInitialChats(loginUserId, new ChatListCallback() {
            @Override
            public void onChatListReceived(List<Chat> chatList) {
                view.showChatList(chatList);

//                unreadMessageManager.initializeUnreadCount(chatList);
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
     * @author Zhongwei Zhang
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
     * @author Zhongwei Zhang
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
     * @author Zhongwei Zhang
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


//        } else {
////            unreadMessageManager.incrementUnread(message.getChatId());
//        }

    }
    /**
     * Handles the message receiving logic when the user is in the chat view.
     *
     * @author Zhongwei Zhang
     */
    private void handleChatViewState(Message message) {
//        unreadMessageManager.incrementUnread(message.getChatId());
        view.updateChat(new Chat(
                ChatIdGenerator.decodeChatId( message.getChatId()),
                message.getTimestamp(),
                message.getContent(),
                ChatIdGenerator.decodeChatId( message.getChatId()),
                0
//                unreadMessageManager.getUnreadCount(message.getChatId())
        ));
    }
    /**
     * This method is called when the view is no longer needed.
     * And cleans up the resources.
     *
     * @author Zhongwei Zhang
     */
    @Override
    public void detachView() {
        isListening = false;
        this.view = null;
        this.repository.detachView();
//        this.userRepository.detachView();
//        unreadMessageManager.detachView();

    }


}

