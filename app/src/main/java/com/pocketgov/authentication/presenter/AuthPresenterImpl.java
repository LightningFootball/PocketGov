package com.pocketgov.authentication.presenter;

import com.pocketgov.authentication.model.Credentials;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.view.auth.AuthView;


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
    public void onAuthenticate(Credentials credentials) {
        if(authentication.isEmpty(credentials)) {
            view.onShowInputEmpty(); // if username or password entered is empty, show the message.
        } else {
            //Check whether the username exists in the database.
            if(authentication.checkUsername(credentials)){
                if(authentication.authenticate(credentials)){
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
}
