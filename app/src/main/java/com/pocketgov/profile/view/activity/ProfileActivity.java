package com.pocketgov.profile.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pocketgov.R;
import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

import com.pocketgov.PocketGovApp;
import com.pocketgov.authentication.model.User;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.profile.presenter.ProfilePresenter;
import com.pocketgov.profile.ProfileContract;

/**
 * Activity for displaying and managing user profile information.
 * Implements the ProfileContract.View interface to handle UI operations.
 * Allows users to view and modify their profile details and photo.
 *
 * @author Zerun Li @u8014096
 */
public class ProfileActivity extends AppCompatActivity implements ProfileContract.View {
    private static final String TAG = "ProfileActivity";
    private static final int REQUEST_CODE_PICK_IMAGE = 100;
    
    private ProfilePresenter presenter;
    private TextView usernameText;
    private TextView nicknameText;
    private TextView identityText;
    private ImageView profilePhoto;
    private User user;

    /**
     * Initializes the activity, sets up UI components and creates the presenter.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously 
     *                           being shut down, this contains the data it most recently 
     *                           supplied in onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        usernameText = findViewById(R.id.profile_username);
        nicknameText = findViewById(R.id.profile_nickname);
        identityText = findViewById(R.id.profile_identity);
        profilePhoto = findViewById(R.id.profile_avatar);

        user = (User) getIntent().getSerializableExtra("user");
        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
        presenter = new ProfilePresenter(this, user, storagePresenter);
        presenter.loadUserProfile();

        profilePhoto.setOnClickListener(v -> presenter.onProfilePhotoClicked());
    }

    /**
     * Displays the username and other user information on the UI.
     * Also shows nickname and user identity if available.
     *
     * @param username The username to display
     */
    @Override
    public void showUsername(String username) {
        usernameText.setText(username);
        
        // Also display nickname and userIdentity
        if (user != null) {
            String nickname = user.getNickname();
            if (nickname != null && !nickname.isEmpty()) {
                nicknameText.setText(nickname);
            } else {
                nicknameText.setText(username); // If no nickname, display username
            }
            
            if (user.getUserIdentity() != null) {
                identityText.setText(user.getUserIdentity().toString());
            } else {
                identityText.setText("Citizen");
            }
        }
    }

    /**
     * Displays the user's profile photo using the provided bitmap.
     *
     * @param bitmap The bitmap representing the profile photo
     */
    @Override
    public void showProfilePhoto(Bitmap bitmap) {
        profilePhoto.setImageBitmap(bitmap);
    }

    /**
     * Shows a default profile photo when the user has no custom photo.
     */
    @Override
    public void showDefaultPhoto() {
        profilePhoto.setImageResource(R.drawable.avatar_default);
    }

    /**
     * Displays an error message in logs and shows default photo as fallback.
     *
     * @param message The error message to log
     */
    @Override
    public void showError(String message) {
        Log.e(TAG, message);
        profilePhoto.setImageResource(R.drawable.avatar_default);
    }

    /**
     * Opens the profile photo in fullscreen mode by launching FullscreenImageActivity.
     *
     * @param imageResId Resource ID of the image to display
     */
    @Override
    public void openFullScreenPhoto(int imageResId) {
        Intent intent = new Intent(ProfileActivity.this, FullscreenImageActivity.class);
        intent.putExtra("imageResId", imageResId);
        intent.putExtra("user", user);
        startActivityForResult(intent, FullscreenImageActivity.REQUEST_PHOTO_UPLOAD);
    }
    
    /**
     * Opens the system's photo chooser for selecting a new profile photo.
     */
    @Override
    public void openPhotoChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Choose profile photo"), REQUEST_CODE_PICK_IMAGE);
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
     * Refreshes the user's profile photo after changes by triggering
     * the presenter to reload profile data.
     */
    @Override
    public void refreshUserPhoto() {
        presenter.loadUserProfile();
    }
    
    /**
     * Handles results from activities started for results, including
     * image selection and fullscreen photo operations.
     *
     * @param requestCode The request code originally supplied to startActivityForResult()
     * @param resultCode The integer result code returned by the child activity
     * @param data An Intent which can return result data to the caller
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                presenter.uploadProfilePhoto(selectedImageUri);
            }
        } else if (requestCode == FullscreenImageActivity.REQUEST_PHOTO_UPLOAD && resultCode == RESULT_OK && data != null) {
            boolean photoChanged = data.getBooleanExtra("photo_changed", false);
            if (photoChanged) {
                refreshUserPhoto();
            }
        }
    }
}

