package com.pocketgov.message.turn.repository;

import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import java.util.List;

public interface IMessageRepository {
    boolean sendMessage(MessageDTO messageDTO);

    void loadInitialMessages(String chatId, RepositoryCallback<List<Message>> callback);
    void loadInitialChats(String userId, RepositoryCallback<List<Message>> callback);

    void onMessageReceived( RepositoryCallback<Message> repositoryCallback);

    public interface RepositoryCallback<T> {
        void onSuccess(T data);
        void onError(String errorMessage);
    }



}