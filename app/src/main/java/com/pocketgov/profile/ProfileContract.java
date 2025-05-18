package com.pocketgov.profile;

import android.graphics.Bitmap;
import android.net.Uri;

/**
 * Contract class that defines the interface between View and Presenter
 * for the Profile module. Establishes separation of concerns according to MVP pattern.
 *
 * @author Zerun Li @u8014096
 */
public interface ProfileContract {
    /**
     * View interface, defines UI-related operations, implemented by Activity.
     * Handles visual representation and user interactions for profile management.
     */
    interface View {
        /**
         * Displays the username on the UI
         *
         * @param username The username to display
         */
        void showUsername(String username);

        /**
         * Displays the user's real name (firstName + lastName) on the UI
         *
         * @param realName The real name to display
         */
        void showRealName(String realName);
        
        /**
         * Displays the user's personal identity number on the UI
         *
         * @param personalIdentityNumber The personal identity number to display
         */
        void showPersonalIdentityNumber(String personalIdentityNumber);

        /**
         * Displays the user's profile photo using provided bitmap
         *
         * @param bitmap The bitmap representing the profile photo
         */
        void showProfilePhoto(Bitmap bitmap);

        /**
         * Shows a default profile photo when the user has no custom photo
         */
        void showDefaultPhoto();

        /**
         * Displays an error message and shows default photo as fallback
         *
         * @param message The error message to log
         */
        void showError(String message);

        /**
         * Opens the profile photo in fullscreen mode
         *
         * @param imageResId Resource ID of the image to display
         */
        void openFullScreenPhoto(int imageResId);

        /**
         * Shows a toast message to the user
         *
         * @param message The message to display
         */
        void showToast(String message);

        /**
         * Refreshes the user's profile photo after changes
         */
        void refreshUserPhoto();
    }

    /**
     * Presenter interface, defines business logic operations, implemented by ProfilePresenter.
     * Handles data processing and business rules for profile management.
     */
    interface Presenter {
        /**
         * Loads user profile data including username and photo
         */
        void loadUserProfile();

        /**
         * Handles click event on the profile photo
         */
        void onProfilePhotoClicked();

        /**
         * Uploads a new profile photo from the provided URI
         *
         * @param imageUri URI of the selected image
         */
        void uploadProfilePhoto(Uri imageUri);

        /**
         * Handles the result of a photo upload operation
         *
         * @param success Whether the upload was successful
         * @param message Message describing the result
         */
        void handlePhotoUploadResult(boolean success, String message);
    }
} 