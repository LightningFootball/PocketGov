package com.pocketgov.profile.presenter;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.R;
import com.pocketgov.profile.ProfileContract;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.FileType;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.util.IdGenerator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of the ProfileContract.Presenter interface.
 * Manages user profile data, including profile photo upload and retrieval.
 * Acts as the intermediary between View and data sources.
 *
 * @author Zerun Li @u8014096
 */
public class ProfilePresenter implements ProfileContract.Presenter {
    private static final String TAG = "ProfilePresenter";
    
    private final ProfileContract.View view;
    private final User user;
    private final StoragePresenter storagePresenter;
    private Authentication authentication;
    private Bitmap cachedProfilePhoto; // Added: bitmap for caching the profile photo

    /**
     * Constructor for ProfilePresenter
     * 
     * @param view The view interface implementation
     * @param user The user whose profile is being managed
     * @param storagePresenter The storage presenter for data operations
     */
    public ProfilePresenter(ProfileContract.View view, User user, StoragePresenter storagePresenter) {
        this.view = view;
        this.user = user;
        this.storagePresenter = storagePresenter;
        // Create Authentication instance
        this.authentication = new Authentication(storagePresenter);
        this.authentication.initialize();
    }

    /**
     * Loads and displays user profile information, including username and profile photo.
     * Uses cached photo if available, otherwise retrieves from storage.
     */
    @Override
    public void loadUserProfile() {
        view.showUsername(user.getUsername());
        
        // If profile photo is already cached, use it directly
        if (cachedProfilePhoto != null) {
            view.showProfilePhoto(cachedProfilePhoto);
            return;
        }
        
        Optional<InputStream> photoStreamOptional = user.getUserPhotoStream(storagePresenter);
        if (photoStreamOptional.isPresent()) {
            try (InputStream inputStream = photoStreamOptional.get()) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                if (bitmap != null) {
                    // Cache the decoded bitmap
                    cachedProfilePhoto = bitmap;
                    view.showProfilePhoto(bitmap);
                } else {
                    view.showError("Failed to decode bitmap from stream for user: " + user.getUsername());
                    view.showDefaultPhoto();
                }
            } catch (Exception e) {
                view.showError("Error loading profile photo for user: " + user.getUsername() + ", " + e.getMessage());
                view.showDefaultPhoto();
            }
        } else {
            view.showDefaultPhoto();
        }
    }

    /**
     * Handles user click on profile photo by opening fullscreen view.
     * Currently opens the default avatar resource regardless of cached photo.
     */
    @Override
    public void onProfilePhotoClicked() {
        // Use cached profile photo or default avatar
        view.openFullScreenPhoto(R.drawable.avatar_default);
    }
    
    /**
     * Get the cached profile photo bitmap
     * @return The cached profile photo bitmap, or null if not available
     */
    public Bitmap getCachedProfilePhoto() {
        return cachedProfilePhoto;
    }
    
    /**
     * Uploads a new profile photo from the provided image URI.
     * Compresses the image, creates appropriate metadata, and saves to storage.
     * 
     * @param imageUri URI of the selected image
     */
    @Override
    public void uploadProfilePhoto(Uri imageUri) {
        try {
            // Get standardized avatar filename
            String fileName = user.getUsername() + "_avatar";
            
            // Generate fixed UUID from filename
            UUID photoUuid = IdGenerator.generateNameBasedUuid(fileName);
            
            // Get InputStream from Uri
            ContentResolver contentResolver = ((android.content.Context) view).getContentResolver();
            InputStream inputStream = contentResolver.openInputStream(imageUri);
            
            if (inputStream == null) {
                handlePhotoUploadResult(false, "Unable to read selected image");
                return;
            }
            
            // Compress image to JPEG format
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();
            
            if (bitmap == null) {
                handlePhotoUploadResult(false, "Unable to decode selected image");
                return;
            }
            
            // Cache bitmap before upload
            cachedProfilePhoto = bitmap;
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos);
            byte[] imageData = baos.toByteArray();
            ByteArrayInputStream bais = new ByteArrayInputStream(imageData);
            
            // Create metadata, ensuring all required ObjectFileInfo fields are included
            Map<String, String> metadata = new HashMap<>();
            // Use lowercase key names consistently
            metadata.put("filename", fileName);
            metadata.put("createdtime", Instant.now().toString());
            metadata.put("version", "1");
            metadata.put("username", user.getUsername());
            metadata.put("filetype", "avatar");
            
            // Create ObjectFileInfo object
            ObjectFileInfo fileInfo = ObjectFileInfo.builder(
                    photoUuid,
                    fileName,
                    imageData.length,
                    FileType.JPEG,
                    Instant.now(), // createdTime must not be null
                    1)            // version must be greater than 0
                    .withMetadata(metadata)
                    .build();
            
            // Create storage request
            StorageRequest<InputStream> uploadRequest = new StorageRequest.Builder<InputStream>()
                    .operationType(OperationType.WRITE)
                    .storageType(StorageType.UNSTRUCTURED)
                    .uuid(photoUuid)
                    .data(bais)
                    .fileInfo(fileInfo)
                    .build();
            
            // Execute upload request
            StorageResponse<InputStream> response = storagePresenter.executeRequest(uploadRequest);
            
            if (response.isSuccess()) {
                // Update avatar UUID in user object
                updateUserPhotoUuid(photoUuid);
                handlePhotoUploadResult(true, "Profile photo uploaded successfully");
            } else {
                handlePhotoUploadResult(false, "Failed to upload profile photo: " + response.getMessage());
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Exception occurred while uploading profile photo", e);
            handlePhotoUploadResult(false, "Error uploading profile photo: " + e.getMessage());
        }
    }
    
    /**
     * Handles the result of a photo upload operation.
     * Refreshes the view if successful and shows a toast message.
     * 
     * @param success Whether the upload was successful
     * @param message Result message to display to user
     */
    @Override
    public void handlePhotoUploadResult(boolean success, String message) {
        if (success) {
            view.refreshUserPhoto();
        }
        view.showToast(message);
    }
    
    /**
     * Update the profile photo UUID in user object and save to storage.
     * Also updates the current user instance to reflect changes immediately.
     * 
     * @param photoUuid The new profile photo UUID
     */
    private void updateUserPhotoUuid(UUID photoUuid) {
        try {
            // 1. Find user
            Optional<User> foundUser = authentication.findUserByUsername(user.getUsername());
            if (!foundUser.isPresent()) {
                Log.e(TAG, "User not found: " + user.getUsername());
                return;
            }
            
            // 2. Update user photo UUID
            User updatedUser = foundUser.get();
            updatedUser.setPhotoUuid(photoUuid);
            
            // 3. Save updated user information
            boolean success = authentication.updateUser(updatedUser);
            
            if (success) {
                Log.d(TAG, "User " + user.getUsername() + " photo UUID updated to: " + photoUuid);
                
                // Also update current user object to display new photo in current session
                user.setPhotoUuid(photoUuid);
            } else {
                Log.e(TAG, "Failed to save user information: " + user.getUsername());
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception occurred while updating user photo", e);
        }
    }
    
    /**
     * Extract filename from a given URI.
     * 
     * @param uri The URI to extract filename from
     * @param contentResolver ContentResolver to use for content URI resolution
     * @return The extracted filename or null if not found
     */
    private String getFileName(Uri uri, ContentResolver contentResolver) {
        try {
            String scheme = uri.getScheme();
            if (scheme.equals("content")) {
                String[] projection = {MediaStore.Images.ImageColumns.DISPLAY_NAME};
                android.database.Cursor cursor = contentResolver.query(uri, projection, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.DISPLAY_NAME);
                    String fileName = cursor.getString(columnIndex);
                    cursor.close();
                    return fileName;
                }
            } else if (scheme.equals("file")) {
                return uri.getLastPathSegment();
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to get filename", e);
        }
        return null;
    }
} 