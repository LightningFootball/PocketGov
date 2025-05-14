package com.pocketgov.main.view.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.main.HomeContract;
import com.pocketgov.main.presenter.HomePresenter;
import com.pocketgov.main.view.fragment.HomeFragment;
import com.pocketgov.message.view.fragment.ChatFragment;
import com.pocketgov.message.view.fragment.ChatFragmentAdapter;
import com.pocketgov.message.view.fragment.ChatListFragment;
import com.pocketgov.passport.view.activity.PassportActivity;
import com.pocketgov.profile.view.fragment.ProfileFragment;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.google.android.material.button.MaterialButton;

import java.util.HashMap;
import java.util.Map;

/**
 * Home screen activity that implements the main user interface
 * and navigation for the application
 *
 * @author Zerun Li @u8014096
 * @author Junling Yu @u8013765
 */
public class HomeActivity extends AppCompatActivity implements 
        HomeFragment.OnHomeInteractionListener,
        ChatListFragment.OnChatSelectedListener,
        ChatFragmentAdapter {
    
    private static final String TAG = "HomeActivity";
    
    // Fragment identifiers
    private static final String FRAGMENT_HOME = "home";
    private static final String FRAGMENT_CHAT_LIST = "chat_list";
    private static final String FRAGMENT_CHAT = "chat";
    private static final String FRAGMENT_PROFILE = "profile";
    
    private User user;
    private Authentication authentication;
    private StoragePresenter storagePresenter;
    
    // Bottom navigation components
    private LinearLayout navHome, navMessage, navProfile;
    private ImageView navHomeIcon, navMessageIcon, navProfileIcon;
    private TextView navHomeText, navMessageText, navProfileText;
    
    // Currently selected navigation item
    private LinearLayout currentSelectedNav;
    
    // Current chat ID for chat fragment
    private String currentChatId;
    
    // Cache for fragments to avoid recreating them
    private HomeFragment homeFragment;
    private ChatListFragment chatListFragment;
    private ProfileFragment profileFragment;
    private ChatFragment activeChatFragment;
    
    // Currently active fragment
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        
        // Initialize bottom navigation components
        initBottomNavigation();

        // Get user object
        user = (User) getIntent().getSerializableExtra("user");

        // Asynchronously initialize StoragePresenter and Authentication
        new Thread(() -> {
            storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
            authentication = new Authentication(storagePresenter);

            // Update UI on the main thread after initialization
            runOnUiThread(() -> {
                if (savedInstanceState == null) {
                    // Initialize fragments: home immediately, others delayed
                    initializeFragments();
                }
                // Note: onRestoreInstanceState handles fragment restoration if savedInstanceState is not null.
                // Authentication and storagePresenter are now available for restored fragments.

                // Default select home tab visually.
                // Actual fragment shown is determined by initializeFragments or onRestoreInstanceState.
                selectNavItem(navHome);
            });
        }).start();
    }
    
    /**
     * Initialize all fragments and add them to fragment manager.
     * HomeFragment is initialized immediately. ChatListFragment and ProfileFragment are initialized with a delay.
     */
    private void initializeFragments() {
        // Create and show homeFragment immediately
        homeFragment = HomeFragment.newInstance(user);

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.add(R.id.fragment_container, homeFragment, FRAGMENT_HOME);
        // homeFragment will be shown as it's set to activeFragment
        transaction.commit();

        // Set the active fragment
        activeFragment = homeFragment;

        // Delay initialization of other fragments
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Check if activity is still valid
            if (isFinishing() || isDestroyed()) {
                return;
            }

            FragmentManager fm = getSupportFragmentManager();
            FragmentTransaction delayedTransaction = fm.beginTransaction();
            boolean transactionNeeded = false;

            // Initialize chatListFragment if not already present
            if (fm.findFragmentByTag(FRAGMENT_CHAT_LIST) == null) {
                // Create and assign to member variable only if we are truly creating it now
                ChatListFragment newChatListFragment = ChatListFragment.newInstance(user);
                delayedTransaction.add(R.id.fragment_container, newChatListFragment, FRAGMENT_CHAT_LIST).hide(newChatListFragment);
                // Assign to member variable after adding, so it's managed by FragmentManager
                this.chatListFragment = newChatListFragment;
                transactionNeeded = true;
            }

            // Initialize profileFragment if not already present
            if (fm.findFragmentByTag(FRAGMENT_PROFILE) == null) {
                ProfileFragment newProfileFragment = ProfileFragment.newInstance(user);
                delayedTransaction.add(R.id.fragment_container, newProfileFragment, FRAGMENT_PROFILE).hide(newProfileFragment);
                this.profileFragment = newProfileFragment;
                transactionNeeded = true;
            }

            if (transactionNeeded) {
                // Using commit instead of commitAllowingStateLoss, assuming activity state is managed.
                // If "IllegalStateException: Can not perform this action after onSaveInstanceState" occurs,
                // this might need to be re-evaluated for specific lifecycle race conditions.
                delayedTransaction.commit();
            }
        }, 250); // Delay of 250ms, can be adjusted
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
            // 无论当前处于什么Fragment，直接切换到Home
            navigateToFragment(FRAGMENT_HOME);
        });
        
        navMessage.setOnClickListener(v -> {
            // 无论当前处于什么Fragment，直接切换到Message列表
            navigateToFragment(FRAGMENT_CHAT_LIST);
        });
        
        navProfile.setOnClickListener(v -> {
            // 无论当前处于什么Fragment，直接切换到Profile
            navigateToFragment(FRAGMENT_PROFILE);
        });
    }
    
    /**
     * 统一的导航方法，根据目标Fragment类型切换到对应页面
     * @param targetFragmentTag 目标Fragment的标签
     */
    private void navigateToFragment(String targetFragmentTag) {
        // 首先处理UI状态
        switch (targetFragmentTag) {
            case FRAGMENT_HOME:
                selectNavItem(navHome);
                break;
            case FRAGMENT_CHAT_LIST:
                selectNavItem(navMessage);
                break;
            case FRAGMENT_PROFILE:
                selectNavItem(navProfile);
                break;
        }
        
        // 清理返回栈
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        }
        
        // 等待下一轮消息循环再执行Fragment切换，避免事务嵌套
        new Handler(Looper.getMainLooper()).post(() -> {
            // 根据目标Fragment标签切换到对应页面
            switch (targetFragmentTag) {
                case FRAGMENT_HOME:
                    showHomeFragment();
                    break;
                case FRAGMENT_CHAT_LIST:
                    showChatListFragment();
                    break;
                case FRAGMENT_PROFILE:
                    showProfileFragment();
                    break;
            }
        });
    }
    
    /**
     * 清理活跃的聊天Fragment
     */
    private void clearActiveChatFragment() {
        if (activeChatFragment != null) {
            // 清理返回栈
            if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getSupportFragmentManager().popBackStack();
            }
            
            // 移除Fragment
            FragmentTransaction removeTransaction = getSupportFragmentManager().beginTransaction();
            removeTransaction.remove(activeChatFragment);
            removeTransaction.commit();
            
            // 重置状态
            currentChatId = null;
            activeChatFragment = null;
        }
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
    
    /**
     * Shows the home fragment
     */
    private void showHomeFragment() {
        // If fragment is not created yet (e.g., after configuration change or if not yet initialized)
        if (homeFragment == null) {
            homeFragment = (HomeFragment) getSupportFragmentManager().findFragmentByTag(FRAGMENT_HOME);
            if (homeFragment == null) { // Still null, create and add it
                homeFragment = HomeFragment.newInstance(user);
                addFragmentIfNeeded(homeFragment, FRAGMENT_HOME); // This adds and hides
            }
        } else {
            // Refresh the user profile data if fragment already exists
            homeFragment.refreshUserProfile();
        }
        
        showFragment(homeFragment);
    }
    
    /**
     * Shows the chat list fragment
     */
    private void showChatListFragment() {
        // If fragment is not created yet (e.g., after configuration change or before delayed init)
        if (chatListFragment == null) {
            chatListFragment = (ChatListFragment) getSupportFragmentManager().findFragmentByTag(FRAGMENT_CHAT_LIST);
            if (chatListFragment == null) { // Still null, create and add it
                chatListFragment = ChatListFragment.newInstance(user);
                addFragmentIfNeeded(chatListFragment, FRAGMENT_CHAT_LIST);
            }
        }
        
        showFragment(chatListFragment);
    }
    
    /**
     * Shows the chat fragment with a specific chat ID
     * 
     * @param chatId The ID of the chat to show
     */
    private void showChatFragment(String chatId) {
        // 确保消息图标保持选中状态
        selectNavItem(navMessage);
        
        // Create a new chat fragment for the specific chat
        ChatFragment chatFragment = ChatFragment.newInstance(chatId, user);
        
        // Add to fragment manager if it's not already there
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        
        // Hide current active fragment
        if (activeFragment != null) {
            transaction.hide(activeFragment);
        }
        
        // If we have an active chat fragment, remove it from the manager
        if (activeChatFragment != null) {
            transaction.remove(activeChatFragment);
        }
        
        // Add the new chat fragment and show it
        transaction.add(R.id.fragment_container, chatFragment, FRAGMENT_CHAT);
        transaction.show(chatFragment);
        transaction.addToBackStack(null);
        transaction.commit();
        
        // Update references
        activeChatFragment = chatFragment;
        activeFragment = chatFragment;
        
        // Set the current chat ID
        currentChatId = chatId;
    }
    
    /**
     * Shows the profile fragment
     */
    private void showProfileFragment() {
        // If fragment is not created yet (e.g., after configuration change or before delayed init)
        if (profileFragment == null) {
            profileFragment = (ProfileFragment) getSupportFragmentManager().findFragmentByTag(FRAGMENT_PROFILE);
            if (profileFragment == null) { // Still null, create and add it
                profileFragment = ProfileFragment.newInstance(user);
                addFragmentIfNeeded(profileFragment, FRAGMENT_PROFILE);
            }
        }
        
        showFragment(profileFragment);
    }
    
    /**
     * Helper method to add a fragment to the manager if it's not already there
     * 
     * @param fragment The fragment to add
     * @param tag The tag for the fragment
     */
    private void addFragmentIfNeeded(Fragment fragment, String tag) {
        // Check if the fragment is already in the manager
        Fragment existingFragment = getSupportFragmentManager().findFragmentByTag(tag);
        
        if (existingFragment == null) {
            // Fragment is not in the manager, add it
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.add(R.id.fragment_container, fragment, tag);
            
            // Hide it initially since we'll show it later
            transaction.hide(fragment);
            transaction.commit();
        }
    }
    
    /**
     * Helper method to show a fragment and hide others
     * 
     * @param fragmentToShow The fragment to show
     */
    private void showFragment(Fragment fragmentToShow) {
        if (fragmentToShow == activeFragment && fragmentToShow.isAdded() && fragmentToShow.isVisible()) {
            return; // Do nothing if already showing the target fragment
        }

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

        // 1. Clear the entire back stack. This removes ChatFragment if it was on the stack,
        // potentially making ChatListFragment (or whatever was under ChatFragment) visible momentarily.
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }

        // 2. If activeChatFragment was set (even if just popped), ensure its instance is removed and state reset.
        if (activeChatFragment != null) {
            Fragment chatFragInstance = getSupportFragmentManager().findFragmentByTag(FRAGMENT_CHAT);
            if (chatFragInstance != null) {
                transaction.remove(chatFragInstance); // Ensure removal from FragmentManager
            }
            currentChatId = null;
            activeChatFragment = null; // Reset our state tracking
        }

        // 3. Hide all main tab fragments except the one we want to show.
        // This handles the case where popBackStack might have made ChatListFragment visible.
        if (homeFragment != null && homeFragment.isAdded() && homeFragment != fragmentToShow) {
            transaction.hide(homeFragment);
        }
        if (chatListFragment != null && chatListFragment.isAdded() && chatListFragment != fragmentToShow) {
            transaction.hide(chatListFragment);
        }
        if (profileFragment != null && profileFragment.isAdded() && profileFragment != fragmentToShow) {
            transaction.hide(profileFragment);
        }

        // 4. Show the target fragment. It should have been added during initializeFragments.
        if (!fragmentToShow.isAdded()) {
            // This is a fallback, ideally main fragments are always added during init.
            String tag = getTagForFragment(fragmentToShow); // You'll need this helper method
            transaction.add(R.id.fragment_container, fragmentToShow, tag);
            Log.w(TAG, "Fragment " + (tag != null ? tag : "Unknown") + " was added by showFragment; should be pre-added.");
        }
        transaction.show(fragmentToShow);

        transaction.commit();

        activeFragment = fragmentToShow; // Update the active fragment pointer
    }

    // Helper method to get fragment tag (implement as needed)
    private String getTagForFragment(Fragment fragment) {
        if (fragment == homeFragment) return FRAGMENT_HOME;
        if (fragment == chatListFragment) return FRAGMENT_CHAT_LIST;
        if (fragment == profileFragment) return FRAGMENT_PROFILE;
        return null; // ChatFragment is handled by showChatFragment, not this generic one
    }
    
    @Override
    public void onBackPressed() {
        // If chat fragment is active, go back to chat list
        if (activeFragment == activeChatFragment) {
            // 避免嵌套事务，使用新的Handler延迟执行
            new Handler(Looper.getMainLooper()).post(() -> {
                clearActiveChatFragment();
                showChatListFragment();
            });
            return;
        }
        
        // If not on home fragment, go back to home
        if (activeFragment != homeFragment) {
            // 避免嵌套事务，使用新的Handler延迟执行
            new Handler(Looper.getMainLooper()).post(() -> {
                selectNavItem(navHome);
                showHomeFragment();
            });
        } else {
            super.onBackPressed();
        }
    }
    
    /**
     * Implementation of OnHomeInteractionListener
     * Called when the profile button is clicked in HomeFragment
     */
    @Override
    public void onProfileClicked(User user) {
        // 避免嵌套事务，使用直接的导航方法
        selectNavItem(navProfile);
        showProfileFragment();
    }
    
    /**
     * Implementation of OnHomeInteractionListener
     * Called when the message button is clicked in HomeFragment
     */
    @Override
    public void onMessageClicked() {
        // 避免嵌套事务，使用直接的导航方法
        selectNavItem(navMessage);
        showChatListFragment();
    }
    
    /**
     * Implementation of ChatListFragment.OnChatSelectedListener
     * Called when a chat is selected in the chat list
     */
    @Override
    public void onChatSelected(String chatId, User user) {
        showChatFragment(chatId);
    }
    
    /**
     * Implementation of ChatFragmentAdapter
     * Provides Authentication object to chat fragment
     */
    @Override
    public Authentication getAuthentication() {
        return authentication;
    }

    /**
     * Implementation of ChatFragmentAdapter
     * Called when a chat is closed
     */
    @Override
    public void onChatClosed(String chatId) {
        // 避免嵌套事务，使用新的Handler延迟执行
        new Handler(Looper.getMainLooper()).post(() -> {
            clearActiveChatFragment();
            showChatListFragment();
        });
    }

    /**
     * Implementation of ChatFragmentAdapter
     * Called when a new message is received
     */
    @Override
    public void onNewMessageReceived(String chatId) {
        Log.d(TAG, "New message received from " + chatId);
    }
    
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save current active fragment and navigation state
        if (activeFragment != null) {
            getSupportFragmentManager().putFragment(outState, "activeFragment", activeFragment);
        }
    }
    
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        
        if (savedInstanceState != null) {
            // Restore fragments
            homeFragment = (HomeFragment) getSupportFragmentManager().findFragmentByTag(FRAGMENT_HOME);
            chatListFragment = (ChatListFragment) getSupportFragmentManager().findFragmentByTag(FRAGMENT_CHAT_LIST);
            profileFragment = (ProfileFragment) getSupportFragmentManager().findFragmentByTag(FRAGMENT_PROFILE);
            activeChatFragment = (ChatFragment) getSupportFragmentManager().findFragmentByTag(FRAGMENT_CHAT);
            
            // Restore active fragment
            Fragment restoredFragment = getSupportFragmentManager().getFragment(savedInstanceState, "activeFragment");
            if (restoredFragment != null) {
                activeFragment = restoredFragment;
                showFragment(activeFragment);
            } else {
                // Default to home fragment
                showHomeFragment();
            }
        }
    }
}
