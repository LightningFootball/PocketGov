package com.pocketgov.main.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.passport.view.activity.PassportActivity;
import com.pocketgov.profile.view.activity.ProfileActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Button btnGoServices = findViewById(R.id.btn_id);
        ImageButton btnGoProfile = findViewById(R.id.btn_my_icon);

        btnGoServices.setOnClickListener(v -> {
            // Jump to ID page
            Intent intent = new Intent(HomeActivity.this, PassportActivity.class);
            User user = (User) getIntent().getSerializableExtra("user");
            intent.putExtra("user", user);
            startActivity(intent);
        });

        btnGoProfile.setOnClickListener(v -> {
            // Jump to Profile page
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            User user = (User) getIntent().getSerializableExtra("user");
            intent.putExtra("user", user);
            startActivity(intent);
        });
    }
}
