package com.pocketgov.view.profile;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pocketgov.R;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        String username = getIntent().getStringExtra("username");

        TextView usernameText = findViewById(R.id.profile_username);
        ImageView profilePhoto = findViewById(R.id.profile_avatar);

        usernameText.setText(username);
        profilePhoto.setImageResource(R.drawable.avatar_default); //TODO: change file path, change file path in activity_profile.xml
    }
}

