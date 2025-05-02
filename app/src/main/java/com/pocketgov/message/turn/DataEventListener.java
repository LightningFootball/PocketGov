package com.pocketgov.message.turn;

public interface DataEventListener<T> {

    void onDataChanged(T data);


    void onError(ChatError error);
}
