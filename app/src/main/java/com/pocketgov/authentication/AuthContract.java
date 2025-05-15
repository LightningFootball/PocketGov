package com.pocketgov.authentication;

import com.pocketgov.authentication.model.User;

/**
 * Defines the contract between the View and the Presenter for the Authentication feature.
 * This follows the MVP (Model-View-Presenter) pattern.
 *
 * @author Zerun Li @u8014096
 */
public interface AuthContract {

    /**
     * Defines the methods that the View (e.g., Activity/Fragment) must implement.
     */
    interface View {
        /**
         * Called when authentication is successful.
         *
         * @param user The authenticated user object containing user details.
         */
        void showLoginSuccess(User user);

        /**
         * Called when authentication fails.
         *
         * @param message A message explaining the reason for failure (e.g., "Invalid Username", "Wrong Password").
         */
        void showLoginFailure(String message);

        /**
         * Called when the username or password input is empty.
         */
        void showInputEmpty();

        // Add other view methods as needed, e.g.:
        // void showProgress();
        // void hideProgress();
        // void navigateToHomeScreen();
    }

    /**
     * Defines the methods that the Presenter must implement.
     */
    interface Presenter {
        /**
         * Initiates the authentication process with the provided credentials.
         *
         * @param username The username entered by the user.
         * @param password The password entered by the user.
         */
        void authenticate(String username, String password);

        /**
         * Called when the view is destroyed to clean up resources.
         * This is good practice to prevent memory leaks.
         */
        void detachView();

        // Add other presenter methods as needed, e.g.:
        // void start(); // If presenter needs initialization logic
        // void onForgotPasswordClicked();
    }
}
