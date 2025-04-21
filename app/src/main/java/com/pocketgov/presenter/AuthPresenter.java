package com.pocketgov.presenter;

import com.pocketgov.model.AccessInfo;
import com.pocketgov.model.User;

import com.pocketgov.model.AccessInfo;

/**
 * Define the presenter interface for handling login operations.
 */
public interface AuthPresenter {
    /**
     * Authenticate the login Information entered.
     * @param accessInfo The user's credentials containing the username and password.
     */
    void onAuthenticate(AccessInfo accessInfo);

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
     * Show the information of the logged User.
     * @param user the logged user
     */
    void onShowUserInfo(User user);

}
