package com.pocketgov.main.presenter;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.main.HomeContract;
import com.pocketgov.storage.presenter.StoragePresenter;

import java.io.InputStream;
import java.util.Optional;

/**
 * Home screen presenter that implements the business logic
 * for loading and displaying user profile information
 *
 * @author Zerun Li @u8014096
 */
public class HomePresenter implements HomeContract.Presenter {
    private static final String TAG = "HomePresenter";
    
    private final HomeContract.View view;
    private final StoragePresenter storagePresenter;

    private final User user;

    private Bitmap cachedProfilePhoto;

    /**
     * Constructor for HomePresenter
     * 
     * @param view the view interface implementation
     * @param user the current user object
     * @param storagePresenter the storage presenter instance for accessing user data
     */
    public HomePresenter(HomeContract.View view, User user, StoragePresenter storagePresenter) {
        this.view = view;
        this.user = user;
        this.storagePresenter = storagePresenter;
    }

    /**
     * Loads the user profile photo from storage or uses cached version if available
     */
    @Override
    public void loadUserProfile() {
        // If the cached profile photo exists, use it directly
        if (cachedProfilePhoto != null) {
            view.showProfilePhoto(cachedProfilePhoto);
            return;
        }
        
        // Read the user profile photo from the storage
        Optional<InputStream> photoStreamOptional = user.getUserPhotoStream(storagePresenter);
        if (photoStreamOptional.isPresent()) {
            try (InputStream inputStream = photoStreamOptional.get()) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                if (bitmap != null) {
                    // Cache the decoded bitmap
                    cachedProfilePhoto = bitmap;
                    view.showProfilePhoto(bitmap);
                } else {
                    view.showError("Failed to decode user profile photo: " + user.getUsername());
                    view.showDefaultPhoto();
                }
            } catch (Exception e) {
                view.showError("Error loading user profile photo: " + user.getUsername() + ", " + e.getMessage());
                view.showDefaultPhoto();
            }
        } else {
            view.showDefaultPhoto();
        }
    }

    /**
     * Handles profile photo click events
     * Note: The actual click handling is implemented in the Activity
     */
    @Override
    public void onProfilePhotoClicked() {
        // The processing of clicking the profile photo is implemented in the Activity
    }
    
    /**
     * Returns the cached profile photo bitmap
     * @return The cached profile photo bitmap, or null if it doesn't exist
     */
    public Bitmap getCachedProfilePhoto() {
        return cachedProfilePhoto;
    }
} 