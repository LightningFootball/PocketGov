package pocketgov.presenter;

import pocketgov.model.AccessInfo;

/**
 * Implementation of LoginPresenter
 */
public class AuthPresenterImpl implements AuthPresenter {
    //TODO: Need interfaces in AuthView:
    //    void showLoginSuccess(); show success when the username is valid and the password is correct
    //    void showLoginFailure(); show failure when the username is valid and the password is wrong
    //    void showInputEmpty(); show a massage like "The input cannot be empty" when username or password is empty.

    @Override
    public void onAuthenticate(AccessInfo accessInfo) {

    }
}
