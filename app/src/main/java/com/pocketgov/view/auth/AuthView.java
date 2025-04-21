package com.pocketgov.view.auth;

public interface AuthView {

    void onShowLoginSuccess(); // show success when the username is valid and the password is correct
    void onShowLoginFailure(String message); // show failure when the username is valid and the password is wrong
    void onShowInputEmpty(); // show a massage like "The input cannot be empty" when username or password is empty.
}
