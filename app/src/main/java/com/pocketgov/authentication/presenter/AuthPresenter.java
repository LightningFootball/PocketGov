package com.pocketgov.authentication.presenter;

import com.pocketgov.authentication.AuthContract;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;

import java.util.Objects;

/**
 * Implementation of the Authentication Presenter contract.
 * Handles the communication between the View and the Authentication model.
 *
 * @author Zerun Li @u8014096
 */
public class AuthPresenter implements AuthContract.Presenter {
    private final Authentication authenticationModel;
    private AuthContract.View view; // View can be detached

    /**
     * Constructs the presenter.
     *
     * @param view                The view associated with this presenter.
     * @param authenticationModel The authentication model (logic handler).
     * @throws NullPointerException if either view or authenticationModel is null
     */
    public AuthPresenter(AuthContract.View view, Authentication authenticationModel) {
        this.view = Objects.requireNonNull(view, "View cannot be null in constructor");
        this.authenticationModel = Objects.requireNonNull(authenticationModel, "Authentication model cannot be null");
    }

    /**
     * Authenticates a user with the provided credentials.
     * Shows appropriate messages on the view based on authentication result.
     *
     * @param username The username entered by the user.
     * @param password The password entered by the user.
     */
    @Override
    public void authenticate(String username, String password) {
        // Ensure view is still attached
        if (view == null) {
            System.err.println("AuthPresenterImpl: View is detached, cannot perform authentication.");
            return;
        }

        if (authenticationModel.isEmpty(username, password)) {
            view.showInputEmpty();
        } else {
            // Check if the username exists first (optional, authenticate handles this)
            // boolean userExists = authenticationModel.findLoggedUser(username); // findLoggedUser might be redundant now

            if (authenticationModel.authenticate(username, password)) {
                User loggedInUser = authenticationModel.getLoggedInUser();
                if (loggedInUser != null) {
                    view.showLoginSuccess(loggedInUser);
                } else {
                    // This case should ideally not happen if authenticate returns true
                    view.showLoginFailure("Login successful but failed to retrieve user data.");
                }
            } else {
                // Determine specific failure reason if possible
                if (!authenticationModel.findUserByUsername(username).isPresent()) {
                    view.showLoginFailure("Invalid Username");
                } else {
                    view.showLoginFailure("Wrong Password");
                }
            }
        }
    }

    /**
     * Detaches the view from the presenter.
     * Called when the view is destroyed to prevent memory leaks.
     */
    @Override
    public void detachView() {
        this.view = null; // Release the view reference
        // Optionally, cancel any ongoing background tasks associated with the view
        System.out.println("AuthPresenterImpl: View detached.");
    }
}
