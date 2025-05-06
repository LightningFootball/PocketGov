package com.pocketgov.profile.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pocketgov.R;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import com.pocketgov.PocketGovApp;
import com.pocketgov.authentication.model.User;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.util.ui.FullscreenImageActivity;

import java.io.InputStream;
import java.util.Optional;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView usernameText = findViewById(R.id.profile_username);
        ImageView profilePhoto = findViewById(R.id.profile_avatar);

        // HomeActivity.java passes user object to ProfileActivity
        User user = (User) getIntent().getSerializableExtra("user");
        String username = user.getUsername();

        usernameText.setText(username);

        // Get the shared StoragePresenter instance from the Application class
        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();

        // Attempt to load the user's photo from storage using the shared presenter
        Optional<InputStream> photoStreamOptional = user.getUserPhotoStream(storagePresenter);

        // TODO:The current profile photo cannot be displayed correctly because the photo was manually uploaded
        //  via the MinIO web interface, so it lacks metadata. This causes errors during download.
        //  A photo upload feature needs to be implemented in the future.
        Bitmap bitmap = null;
        if (photoStreamOptional.isPresent()) {
            try (InputStream inputStream = photoStreamOptional.get()) {
                bitmap = BitmapFactory.decodeStream(inputStream);
                if (bitmap != null) {
                    profilePhoto.setImageBitmap(bitmap);
                } else {
                    Log.e("ProfileActivity", "Failed to decode bitmap from stream for user: " + username);
                    profilePhoto.setImageResource(R.drawable.avatar_default); // Fallback
                }
            } catch (Exception e) {
                Log.e("ProfileActivity", "Error loading profile photo for user: " + username, e);
                profilePhoto.setImageResource(R.drawable.avatar_default); // Fallback on error
            }
        } else {
            // If no photo stream is available, use the default avatar
            profilePhoto.setImageResource(R.drawable.avatar_default);
        }

        profilePhoto.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, FullscreenImageActivity.class);
            intent.putExtra("imageResId", R.drawable.avatar_default); //TODO: change file path
            startActivity(intent);
        });
    }
}

