package com.pocketgov.view.main;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.pocketgov.R;
import com.pocketgov.view.identity.IdentityActivity;
import com.pocketgov.view.profile.ProfileActivity;
import com.pocketgov.view.services.ServicesActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Button btnGoServices = findViewById(R.id.btn_id);
        Button btnGoProfile = findViewById(R.id.btn_profile);

        btnGoServices.setOnClickListener(v -> {
            // Jump to ID page
            Intent intent = new Intent(HomeActivity.this, IdentityActivity.class);
            startActivity(intent);
        });

        btnGoProfile.setOnClickListener(v -> {
            // Jump to Profile page
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }
}
