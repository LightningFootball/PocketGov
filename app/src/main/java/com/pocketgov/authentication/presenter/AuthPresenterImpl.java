package com.pocketgov.authentication.presenter;

import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.view.auth.AuthView;


/**
 * Implementation of LoginPresenter
 */
public class AuthPresenterImpl implements AuthPresenter {
    private Authentication authentication;
    private AuthView view;


    public AuthPresenterImpl(AuthView view, Authentication authentication) {
        this.view = view;
        this.authentication = authentication;
    }


    @Override
    public void onAuthenticate(String username, String password) {
        if(authentication.isEmpty(username, password)) {
            view.onShowInputEmpty(); // if username or password entered is empty, show the message.
        } else {
            //Check whether the username exists in the database.
            if(authentication.findLoggedUser(username)){
                if(authentication.authenticate(username, password)){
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
    public void onShowNickname() {

    }

    @Override
    public void onShowPhotoUrl() {

    }

    @Override
    public void onShowUuid() {

    }
}
