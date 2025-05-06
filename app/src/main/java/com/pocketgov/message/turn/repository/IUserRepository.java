package com.pocketgov.message.turn.repository;
/**
 * The IUserRepository interface defines the contract for user-related data operations.
 * It includes methods to check if a user exists and to detach the view,
 * which is used to clean up resources and listeners.
 *
 * @author Zhongwei Zhang
 */
public interface IUserRepository {
    boolean doesUserExist(String username);

    void detachView();
}
