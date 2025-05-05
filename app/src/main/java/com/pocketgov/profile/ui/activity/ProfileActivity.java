package com.pocketgov.profile.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.util.ui.FullscreenImageActivity;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        User user = (User) getIntent().getSerializableExtra("user");
        String username = user.getUsername();

        TextView usernameText = findViewById(R.id.profile_username);
        ImageView profilePhoto = findViewById(R.id.profile_avatar);

        usernameText.setText(username);
        profilePhoto.setImageResource(R.drawable.avatar_default); //TODO: change file path, change file path in activity_profile.xml

        profilePhoto.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, FullscreenImageActivity.class);
            intent.putExtra("imageResId", R.drawable.avatar_default); //TODO: change file path
            startActivity(intent);
        });
    }
}

