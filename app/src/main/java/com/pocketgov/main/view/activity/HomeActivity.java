package com.pocketgov.main.view.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.main.HomeContract;
import com.pocketgov.main.presenter.HomePresenter;
import com.pocketgov.message.view.activity.ChatActivity;
import com.pocketgov.passport.view.activity.PassportActivity;
import com.pocketgov.profile.view.activity.ProfileActivity;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.google.android.material.button.MaterialButton;

/**
 * Home screen activity that implements the main user interface
 * and navigation for the application
 *
 * @author Zerun Li
 * @author Junling Yu
 */
public class HomeActivity extends AppCompatActivity implements HomeContract.View {
    private static final String TAG = "HomeActivity";
    
    private HomePresenter presenter;
    private ImageButton btnMyIcon;
    private User user;
    
    // Bottom navigation components
    private LinearLayout navHome, navMessage, navProfile;
    private ImageView navHomeIcon, navMessageIcon, navProfileIcon;
    private TextView navHomeText, navMessageText, navProfileText;
    
    // Main feature buttons
    private MaterialButton btnPassport, btnMessage, btnTax, btnBenefit;
    
    // Currently selected navigation item
    private LinearLayout currentSelectedNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        btnMyIcon = findViewById(R.id.btn_my_icon);
        
        // Initialize main feature buttons
        initMainButtons();
        
        // Initialize bottom navigation components
        initBottomNavigation();

        // Get user object and StoragePresenter
        user = (User) getIntent().getSerializableExtra("user");
        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
        
        // Create HomePresenter and load user avatar
        presenter = new HomePresenter(this, user, storagePresenter);
        presenter.loadUserProfile();

        // Profile icon click event
        btnMyIcon.setOnClickListener(v -> {
            // Navigate to Profile page
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        
        // Select home tab by default
        selectNavItem(navHome);
    }
    
    /**
     * Initializes the main feature buttons and their click listeners
     */
    private void initMainButtons() {
        btnPassport = findViewById(R.id.btn_passport);
        btnMessage = findViewById(R.id.btn_message);
        btnTax = findViewById(R.id.btn_tax);
        btnBenefit = findViewById(R.id.btn_benefit);
        
        // Passport button click event
        btnPassport.setOnClickListener(v -> {
            // Navigate to passport page
            Intent intent = new Intent(HomeActivity.this, PassportActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        
        // Message button click event
        btnMessage.setOnClickListener(v -> {
            // Navigate to chat page
            Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        
        // Tax and benefit buttons are not implemented yet
        btnTax.setOnClickListener(v -> {
            Log.d(TAG, "Tax feature not implemented yet");
        });
        
        btnBenefit.setOnClickListener(v -> {
            Log.d(TAG, "Benefit feature not implemented yet");
        });
    }
    
    /**
     * Initializes the bottom navigation bar and its click listeners
     */
    private void initBottomNavigation() {
        // Find bottom navigation components
        navHome = findViewById(R.id.nav_home);
        navMessage = findViewById(R.id.nav_message);
        navProfile = findViewById(R.id.nav_profile);
        
        navHomeIcon = findViewById(R.id.nav_home_icon);
        navMessageIcon = findViewById(R.id.nav_message_icon);
        navProfileIcon = findViewById(R.id.nav_profile_icon);
        
        navHomeText = findViewById(R.id.nav_home_text);
        navMessageText = findViewById(R.id.nav_message_text);
        navProfileText = findViewById(R.id.nav_profile_text);
        
        // Set click events
        navHome.setOnClickListener(v -> {
            selectNavItem(navHome);
            // No navigation needed for home as we're already on home screen
        });
        
        navMessage.setOnClickListener(v -> {
            selectNavItem(navMessage);
            // Navigate to Chat page
            Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        
        navProfile.setOnClickListener(v -> {
            selectNavItem(navProfile);
            // Navigate to Profile page
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
    }
    
    /**
     * Selects a navigation item and updates the UI accordingly
     * @param navItem The navigation item to select
     */
    private void selectNavItem(LinearLayout navItem) {
        // If already selected, do nothing
        if (currentSelectedNav == navItem) {
            return;
        }
        
        // Deselect previous item
        if (currentSelectedNav != null) {
            currentSelectedNav.setSelected(false);
            
            // Find corresponding icon and text, and deselect them
            if (currentSelectedNav == navHome) {
                navHomeIcon.setSelected(false);
                navHomeText.setSelected(false);
            } else if (currentSelectedNav == navMessage) {
                navMessageIcon.setSelected(false);
                navMessageText.setSelected(false);
            } else if (currentSelectedNav == navProfile) {
                navProfileIcon.setSelected(false);
                navProfileText.setSelected(false);
            }
        }
        
        // Select current item
        navItem.setSelected(true);
        currentSelectedNav = navItem;
        
        // Find corresponding icon and text, and select them
        if (navItem == navHome) {
            navHomeIcon.setSelected(true);
            navHomeText.setSelected(true);
        } else if (navItem == navMessage) {
            navMessageIcon.setSelected(true);
            navMessageText.setSelected(true);
        } else if (navItem == navProfile) {
            navProfileIcon.setSelected(true);
            navProfileText.setSelected(true);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload user avatar when returning from other screens
        if (presenter != null) {
            presenter.loadUserProfile();
        }
    }

    /**
     * Shows the user's profile photo
     * @param bitmap The bitmap image to display
     */
    @Override
    public void showProfilePhoto(Bitmap bitmap) {
        btnMyIcon.setImageBitmap(bitmap);
    }

    /**
     * Shows the default profile photo when user's photo is not available
     */
    @Override
    public void showDefaultPhoto() {
        btnMyIcon.setImageResource(R.drawable.avatar_default);
    }

    /**
     * Shows an error message and displays the default photo
     * @param message The error message to log
     */
    @Override
    public void showError(String message) {
        Log.e(TAG, message);
        showDefaultPhoto();
    }
}
