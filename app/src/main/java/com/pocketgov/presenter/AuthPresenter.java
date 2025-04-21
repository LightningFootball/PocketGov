package com.pocketgov.presenter;

<<<<<<< HEAD:app/src/main/java/pocketgov/presenter/AuthPresenter.java
<<<<<<< HEAD:app/src/main/java/pocketgov/presenter/AuthPresenter.java
import pocketgov.model.AccessInfo;
=======
import com.pocketgov.model.AccessInfo;
import com.pocketgov.model.User;
>>>>>>> 2ed854d (feat: add showUserInfo() and an interface to show all information of the logged user, and add initializeUserInfo() to set user information into a json file.):app/src/main/java/com/pocketgov/presenter/AuthPresenter.java
=======
import com.pocketgov.model.AccessInfo;
>>>>>>> 822b7a5 (refactor: move java files from pocketgov to com.pocketgov directory):app/src/main/java/com/pocketgov/presenter/AuthPresenter.java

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
