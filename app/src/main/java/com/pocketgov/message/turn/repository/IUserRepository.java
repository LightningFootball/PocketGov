package com.pocketgov.message.turn.repository;

public interface IUserRepository {
    boolean doesUserExist(String username);

    void detachView();
}
