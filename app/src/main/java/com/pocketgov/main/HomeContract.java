package com.pocketgov.main;

import android.graphics.Bitmap;

/**
 * Contract class that defines the interaction interfaces between View and Presenter
 *
 * @author Zerun Li @u8014096
 */
public interface HomeContract {
    /**
     * View interface, defines UI-related operations, implemented by Activity
     */
    interface View {
        void showProfilePhoto(Bitmap bitmap);

        void showDefaultPhoto();

        void showError(String message);
    }

    /**
     * Presenter interface, defines business logic operations, implemented by HomePresenter
     */
    interface Presenter {
        void loadUserProfile();

        void onProfilePhotoClicked();
    }
} 