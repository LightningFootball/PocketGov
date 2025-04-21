package com.pocketgov.presenter;

<<<<<<< HEAD:app/src/main/java/pocketgov/presenter/AuthPresenterImpl.java
<<<<<<< HEAD:app/src/main/java/pocketgov/presenter/AuthPresenterImpl.java
import pocketgov.model.AccessInfo;
import pocketgov.model.Authentication;
=======
import com.pocketgov.model.AccessInfo;
import com.pocketgov.model.Authentication;
>>>>>>> 822b7a5 (refactor: move java files from pocketgov to com.pocketgov directory):app/src/main/java/com/pocketgov/presenter/AuthPresenterImpl.java
import pocketgov.view.auth.AuthView;
=======
import com.pocketgov.model.AccessInfo;
import com.pocketgov.model.Authentication;
import com.pocketgov.model.User;
import com.pocketgov.view.auth.AuthView;
>>>>>>> 2ed854d (feat: add showUserInfo() and an interface to show all information of the logged user, and add initializeUserInfo() to set user information into a json file.):app/src/main/java/com/pocketgov/presenter/AuthPresenterImpl.java


/**
 * Implementation of LoginPresenter
 */
public class AuthPresenterImpl implements AuthPresenter {
    private Authentication authentication;
    private AuthView view;

    //TODO: Need interfaces in AuthView:
    //    void onShowLoginSuccess(); show success when the username is valid and the password is correct
    //    void onShowLoginFailure(String message); show failure when the username is valid and the password is wrong
    //    void onShowInputEmpty(); show a massage like "The input cannot be empty" when username or password is empty.

    public AuthPresenterImpl(AuthView view, Authentication authentication) {
        this.view = view;
        this.authentication = authentication;
    }
    @Override
    public void onAuthenticate(AccessInfo accessInfo) {
        if(authentication.isEmpty(accessInfo)) {
            view.onShowInputEmpty(); // if username or password entered is empty, show the message.
        } else {
            //Check whether the username exists in the database.
            if(authentication.checkUsername(accessInfo)){
                if(authentication.authenticate(accessInfo)){
                    view.onShowLoginSuccess();
                }else{
                    view.onShowLoginFailure("Wrong Password");
                }
            }else{
                view.onShowLoginFailure("Invalid Username");
            }
        }
    }

    @Override
    public void onShowLoginSuccess() {
        view.onShowLoginSuccess();
    }

    @Override
    public void onShowLoginFailure(String message) {
        view.onShowLoginFailure(message);
    }

    @Override
    public void onShowInputEmpty() {
        view.onShowInputEmpty();
    }

    @Override
    public void onShowUserInfo(User user) {
        //view.onShowUserInfo;
    }
}
