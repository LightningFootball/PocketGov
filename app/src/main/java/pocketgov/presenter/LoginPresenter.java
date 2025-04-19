package pocketgov.presenter;

import pocketgov.model.AccessInfo;

public interface LoginPresenter {
    /**
     * Define the presenter interface for handling login operations.
     */
    void onLogin(AccessInfo accessInfo);
}
