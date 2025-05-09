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

public class ProfileActivity extends AppCompatActivity implements ProfileContract.View {
    private static final String TAG = "ProfileActivity";
    private static final int REQUEST_CODE_PICK_IMAGE = 100;
    
    private ProfilePresenter presenter;
    private TextView usernameText;
    private TextView nicknameText;
    private TextView identityText;
    private ImageView profilePhoto;
    private User user;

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

    @Override
    public void showUsername(String username) {
        usernameText.setText(username);
        
        // 同时显示nickname和userIdentity
        if (user != null) {
            String nickname = user.getNickname();
            if (nickname != null && !nickname.isEmpty()) {
                nicknameText.setText(nickname);
            } else {
                nicknameText.setText(username); // 如果没有昵称，显示用户名
            }
            
            if (user.getUserIdentity() != null) {
                identityText.setText(user.getUserIdentity().toString());
            } else {
                identityText.setText("公民");
            }
        }
    }

    @Override
    public void showProfilePhoto(Bitmap bitmap) {
        profilePhoto.setImageBitmap(bitmap);
    }

    @Override
    public void showDefaultPhoto() {
        profilePhoto.setImageResource(R.drawable.avatar_default);
    }

    @Override
    public void showError(String message) {
        Log.e(TAG, message);
        profilePhoto.setImageResource(R.drawable.avatar_default);
    }

    @Override
    public void openFullScreenPhoto(int imageResId) {
        Intent intent = new Intent(ProfileActivity.this, FullscreenImageActivity.class);
        intent.putExtra("imageResId", imageResId);
        intent.putExtra("user", user);
        startActivityForResult(intent, FullscreenImageActivity.REQUEST_PHOTO_UPLOAD);
    }
    
    @Override
    public void openPhotoChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "选择头像"), REQUEST_CODE_PICK_IMAGE);
    }
    
    @Override
    public void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void refreshUserPhoto() {
        presenter.loadUserProfile();
    }
    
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

