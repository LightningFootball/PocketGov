package com.pocketgov.profile.view.activity;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.profile.ProfileContract;
import com.pocketgov.profile.presenter.ProfilePresenter;
import com.pocketgov.storage.presenter.StoragePresenter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/**
 * Activity for displaying a profile photo in fullscreen mode.
 * Allows users to save the photo to gallery or upload a new photo.
 * Also implements ProfileContract.View to handle photo-related UI operations.
 *
 * @author Junling Yu @u8013765
 * @author Zerun Li @u8014096
 */
public class FullscreenImageActivity extends AppCompatActivity implements ProfileContract.View {

    public static final int REQUEST_PHOTO_UPLOAD = 200;
    private static final int REQUEST_CODE_PICK_IMAGE = 101;
    
    private ImageView imageView;
    private int imageResId;
    private User user;
    private ProfilePresenter profilePresenter;
    private boolean photoChanged = false;

    private ActivityResultLauncher<String> imagePickerLauncher;

    /**
     * Initializes the activity, sets up UI components, registers the image picker launcher,
     * and attempts to load and display the user's profile photo.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously 
     *                           being shut down, this contains the data it most recently 
     *                           supplied in onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fullscreen_image);

        imageView = findViewById(R.id.fullscreen_image);
        Button saveBtn = findViewById(R.id.btn_save_image);
        Button uploadBtn = findViewById(R.id.btn_upload_photo);

        // Register image picker result handler
        imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    // If user selected an image
                    if (profilePresenter != null) {
                        profilePresenter.uploadProfilePhoto(uri);
                    } else {
                        Toast.makeText(this, "Unable to upload image: ProfilePresenter not initialized", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        );

        // Receive passed parameters
        imageResId = getIntent().getIntExtra("imageResId", -1);
        user = (User) getIntent().getSerializableExtra("user");
        
        // Create own ProfilePresenter instance
        if (user != null) {
            StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
            profilePresenter = new ProfilePresenter(this, user, storagePresenter);
            
            // Try to load user avatar (will also load into cache)
            profilePresenter.loadUserProfile();
        }
        
        // Check if there's a cached avatar, prioritize showing cached avatar
        if (profilePresenter != null && profilePresenter.getCachedProfilePhoto() != null) {
            imageView.setImageBitmap(profilePresenter.getCachedProfilePhoto());
        } else if (imageResId != -1) {
            // If no cache, use passed resource ID
            imageView.setImageResource(imageResId);
        }

        saveBtn.setOnClickListener(v -> saveImageToGallery());
        
        uploadBtn.setOnClickListener(v -> {
            // Open system gallery to select image
            imagePickerLauncher.launch("image/*");
        });
    }
    
    /**
     * Sets the result data when the activity finishes.
     * Includes whether the profile photo has changed.
     */
    @Override
    public void finish() {
        // Set result
        Intent resultIntent = new Intent();
        resultIntent.putExtra("photo_changed", photoChanged);
        setResult(RESULT_OK, resultIntent);
        super.finish();
    }

    /**
     * Saves the currently displayed profile photo to the device's gallery.
     * Uses different approaches depending on the Android version.
     */
    private void saveImageToGallery() {
        Bitmap bitmap;
        
        // Prioritize using cached avatar to save to gallery
        if (profilePresenter != null && profilePresenter.getCachedProfilePhoto() != null) {
            bitmap = profilePresenter.getCachedProfilePhoto();
        } else {
            bitmap = BitmapFactory.decodeResource(getResources(), imageResId);
        }

        String filename = "pocketgov_avatar_" + System.currentTimeMillis() + ".jpg";
        OutputStream fos;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PocketGov");

                ContentResolver resolver = getContentResolver();
                Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

                fos = resolver.openOutputStream(imageUri);
            } else {
                File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "PocketGov");
                if (!directory.exists()) {
                    directory.mkdirs();
                }
                File file = new File(directory, filename);
                fos = new FileOutputStream(file);
                sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file)));
            }

            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.flush();
            fos.close();

            Toast.makeText(this, "Saved to gallery", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    // Implement ProfileContract.View interface methods
    
    /**
     * Not implemented as username display is not needed in fullscreen mode.
     */
    @Override
    public void showUsername(String username) {
        // Not needed to implement
    }

    /**
     * Displays the profile photo using the provided bitmap.
     *
     * @param bitmap The bitmap to display
     */
    @Override
    public void showProfilePhoto(Bitmap bitmap) {
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        }
    }

    /**
     * Shows a default profile photo when no user photo is available.
     */
    @Override
    public void showDefaultPhoto() {
        imageView.setImageResource(R.drawable.avatar_default);
    }

    /**
     * Displays an error message and shows default photo as fallback
     * @param message The error message to log
     */
    @Override
    public void showError(String message) {
        showToast(message);
        showDefaultPhoto();
    }

    /**
     * Not implemented as the activity is already in fullscreen mode.
     */
    @Override
    public void openFullScreenPhoto(int imageResId) {
        // Not needed to implement, already in fullscreen mode
    }

    /**
     * Not implemented as photo choosing is handled by the upload button.
     */
    @Override
    public void openPhotoChooser() {
        // Handled by uploadBtn click event
    }

    /**
     * Shows a toast message to the user.
     *
     * @param message The message to display
     */
    @Override
    public void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Refreshes the displayed profile photo and marks that a change has occurred.
     * The change flag will be returned to the calling activity.
     */
    @Override
    public void refreshUserPhoto() {
        photoChanged = true;
        if (profilePresenter != null) {
            profilePresenter.loadUserProfile();
        }
    }
}
