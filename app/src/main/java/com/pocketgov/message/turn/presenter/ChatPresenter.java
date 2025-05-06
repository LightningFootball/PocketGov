package com.pocketgov.message.turn.presenter;


import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.message.turn.ChatContract;
import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.callback.MessageListCallback;
import com.pocketgov.message.turn.manager.UnreadMessageManager;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.model.MessageRequest;
import com.pocketgov.message.turn.model.UserState;
import com.pocketgov.message.turn.repository.IMessageRepository;
import com.pocketgov.message.turn.repository.IUserRepository;
import com.pocketgov.message.turn.repository.MessageRepository;
import com.pocketgov.message.turn.repository.UserRepository;
import com.pocketgov.message.turn.util.ChatIdGenerator;

import java.util.List;

public class ChatPresenter implements ChatContract.MessagePresenter {
    private final IMessageRepository repository;
    private final IUserRepository userRepository;
    private final String loginUserId;
    private ChatContract.MessageView view;
    private UnreadMessageManager unreadMessageManager;
    private boolean isListening = false;


    public ChatPresenter(Authentication authentication, ChatContract.MessageView view, String loginUserId) {
        this.loginUserId = loginUserId;
        this.repository = new MessageRepository(loginUserId);
        this.userRepository = new UserRepository(authentication) ;
        this.unreadMessageManager = new UnreadMessageManager(null);
        this.view = view;

    }
    /**
      * Initializes the presenter by starting to listen for incoming messages.
      * This method sets up the necessary listeners to handle real-time message updates.
      */
     public void initialize() {
         startListeningForMessages();
     }

    @Override
    public void loadInitialMessages(String ChatId) {
        repository.loadInitialMessages(ChatId, new MessageListCallback() {
            @Override
            public void onMessageListReceived(List<Message> messageList) {
                view.showMessageList(messageList);
                unreadMessageManager.clearUnread(ChatId, loginUserId);


            }

            @Override
            public void onError(String error) {
                view.showError(error);
            }
        } );


    }

    @Override
    public void loadInitialChats() {
        repository.loadInitialChats(loginUserId, new ChatListCallback() {
            @Override
            public void onChatListReceived(List<Chat> chatList) {
                view.showChatList(chatList);
                unreadMessageManager = new UnreadMessageManager(chatList);
            }



            @Override
            public void onError(String error) {
                view.showError(error);

            }

            });



    }

    @Override
    public void sendMessage(MessageRequest message) {
        if (!userRepository.doesUserExist(message.getReceiverId())) {
            view.showError("User does not exist");
            return;

        }
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setSenderId(loginUserId);
        messageDTO.setChatIds(message.getChatIds());
        view.showLoading();
        if(repository.sendMessage(messageDTO)) {
            view.hideLoading();
        }
        else {
            view.hideLoading();
            view.showError("Failed to send message");
        }



    }

public void startListeningForMessages() {
    isListening = true;
    repository.onMessageReceived(new MessageCallback() {
        @Override
        public void onMessageReceived(Message message) {
            if (!isListening) return;
            UserState userState = view.getUserState();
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


    private void handleMessageViewState(Message message, UserState userState) {
        if (message.getChatIds() == userState.getChatId()) {
            view.addMessage(message);
        } else {
            unreadMessageManager.incrementUnread(message.getChatIds());
        }
    }

    private void handleChatViewState(Message message) {
        unreadMessageManager.incrementUnread(message.getChatIds());
        view.updateChat(new Chat(
                message.getChatIds(),
                message.getTimestamp(),
                message.getContent(),
                message.getSenderId(),
                unreadMessageManager.getUnreadCount(message.getChatIds())
        ));
    }

    @Override
    public void detachView() {
        isListening = false;
        this.view = null;
        this.repository.detachView();
        this.userRepository.detachView();
        unreadMessageManager.detachView();

    }


}

