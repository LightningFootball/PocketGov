package com.pocketgov.authentication.presenter;


/**
 * Define the presenter interface for handling login operations.
 */
public interface AuthPresenter {

    /**
     * Authenticate the login Information entered.
     * @param username the entered username
     * @param password the entered password
     */
    void onAuthenticate(String username, String password);

    /**
     * Show success when the username is valid and the password is correct。
     */
    void onShowLoginSuccess();

    /**
     * Show failure when the username is valid and the password is wrong
     */
    void onShowLoginFailure(String message);

    /**
     * Show a massage like "The input cannot be empty" when username or password is empty.
     */
    void onShowInputEmpty();

    /**
     * show the current user's nickname after successfully logging in
     */
    void onShowNickname();

    /**
     * show the current user's photo url after successfully logging in
     */
    void onShowPhotoUrl();

    /**
     * show the current user's UUID after successfully logging in
     */
    void onShowUuid();

}
