package com.pocketgov.authentication.presenter;

import com.pocketgov.authentication.model.Credentials;

/**
 * Define the presenter interface for handling login operations.
 */
public interface AuthPresenter {
    /**
     * Authenticate the login Information entered.
     * @param credentials The user's credentials containing the username and password.
     */
    void onAuthenticate(Credentials credentials);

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

}
