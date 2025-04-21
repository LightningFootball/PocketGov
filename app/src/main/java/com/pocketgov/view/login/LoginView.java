package com.pocketgov.view.login;

public interface LoginView {
    void showLoading();
    void hideLoading();
////////////////////////////////////////
    void showLoginSuccess(); // show success when the username is valid and the password is correct
    void showLoginFailure(); // show failure when the username is valid and the password is wrong
    void showInputEmpty(); // show a massage like "The input cannot be empty" when username or password is empty.
}
