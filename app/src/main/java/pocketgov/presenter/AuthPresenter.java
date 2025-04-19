package pocketgov.presenter;

import pocketgov.model.AccessInfo;

public interface AuthPresenter {
    /**
     * Define the presenter interface for handling login operations.
     */
    void onAuthenticate(AccessInfo accessInfo);
}
