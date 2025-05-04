package com.pocketgov.message.turn.presenter;


import com.pocketgov.message.turn.ChatContract;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.model.MessageRequest;
import com.pocketgov.message.turn.model.UserState;
import com.pocketgov.message.turn.repository.IMessageRepository;
import com.pocketgov.message.turn.repository.MessageRepository;
import com.pocketgov.message.turn.util.ChatIdGenerator;

import java.util.List;

public class ChatPresenter implements ChatContract.MessagePresenter {
    private final IMessageRepository repository;
    private final String loginUserId;
    private ChatContract.MessageView view;
    private UserState userState = UserState.Chatview;

    public ChatPresenter(IMessageRepository repository, String loginUserId) {
        this.loginUserId = loginUserId;
        this.repository = new MessageRepository(loginUserId);
    }


    @Override
    public void loadInitialMessages(String ChatId) {
        repository.loadInitialMessages(ChatId, new IMessageRepository.RepositoryCallback<List<Message>>() {
            @Override
            public void onSuccess(List<Message> data) {
                view.showMessageList(data);
            }

            @Override
            public void onError(String errorMessage) {
                view.showError(errorMessage);
            }
        });

    }

    @Override
    public void loadInitialChats(String userId) {

    }

    @Override
    public void sendMessage(MessageRequest message) {
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setSenderId(loginUserId);
        messageDTO.setChatIds(ChatIdGenerator.generateChatId(messageDTO.getSenderId(), messageDTO.getReceiverId()));
        view.showLoading();
        if(repository.sendMessage(messageDTO)) {
            view.hideLoading();
        }
        else {
            view.showError("Failed to send message");
        }



    }

    @Override
    public void onMessageReceived() {

        if(userState == UserState.Messageview) {

        }
        else if(userState == UserState.Chatview) {

            repository.onMessageReceived(new IMessageRepository.RepositoryCallback<Message>() {
                @Override
                public void onSuccess(Message data) {
                    view.addMessage(data);
                }

                @Override
                public void onError(String errorMessage) {
                    view.showError(errorMessage);
                }
            });
        }
        repository.onMessageReceived(new IMessageRepository.RepositoryCallback<Message>() {
            @Override
            public void onSuccess(Message data) {
                view.addMessage(data);
            }

            @Override
            public void onError(String errorMessage) {
                view.showError(errorMessage);
            }
        });
    }

    @Override
    public void detachView() {

    }

    @Override
    public void changeUserState(UserState userState) {
        this.userState = userState;
    }
}

