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

public class HomeActivity extends AppCompatActivity implements HomeContract.View {
    private static final String TAG = "HomeActivity";
    
    private HomePresenter presenter;
    private ImageButton btnMyIcon;
    private User user;
    
    // 底部导航栏组件
    private LinearLayout navHome, navMessage, navProfile;
    private ImageView navHomeIcon, navMessageIcon, navProfileIcon;
    private TextView navHomeText, navMessageText, navProfileText;
    
    // 主要功能按钮
    private MaterialButton btnPassport, btnMessage, btnTax, btnBenefit;
    
    // 当前选中的导航项
    private LinearLayout currentSelectedNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        btnMyIcon = findViewById(R.id.btn_my_icon);
        
        // 初始化主要功能按钮
        initMainButtons();
        
        // 初始化底部导航栏组件
        initBottomNavigation();

        // 获取用户对象和StoragePresenter
        user = (User) getIntent().getSerializableExtra("user");
        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
        
        // 创建HomePresenter并加载用户头像
        presenter = new HomePresenter(this, user, storagePresenter);
        presenter.loadUserProfile();

        // 右上角头像点击事件
        btnMyIcon.setOnClickListener(v -> {
            // 跳转到Profile页面
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        
        // 默认选中首页
        selectNavItem(navHome);
    }
    
    /**
     * 初始化主要功能按钮
     */
    private void initMainButtons() {
        btnPassport = findViewById(R.id.btn_passport);
        btnMessage = findViewById(R.id.btn_message);
        btnTax = findViewById(R.id.btn_tax);
        btnBenefit = findViewById(R.id.btn_benefit);
        
        // 护照按钮点击事件
        btnPassport.setOnClickListener(v -> {
            // 跳转到护照页面
            Intent intent = new Intent(HomeActivity.this, PassportActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        
        // 消息按钮点击事件
        btnMessage.setOnClickListener(v -> {
            // 跳转到聊天页面
            Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        
        // 税务和福利按钮暂无功能
        btnTax.setOnClickListener(v -> {
            Log.d(TAG, "税务功能暂未实现");
        });
        
        btnBenefit.setOnClickListener(v -> {
            Log.d(TAG, "福利功能暂未实现");
        });
    }
    
    /**
     * 初始化底部导航栏
     */
    private void initBottomNavigation() {
        // 找到底部导航栏组件
        navHome = findViewById(R.id.nav_home);
        navMessage = findViewById(R.id.nav_message);
        navProfile = findViewById(R.id.nav_profile);
        
        navHomeIcon = findViewById(R.id.nav_home_icon);
        navMessageIcon = findViewById(R.id.nav_message_icon);
        navProfileIcon = findViewById(R.id.nav_profile_icon);
        
        navHomeText = findViewById(R.id.nav_home_text);
        navMessageText = findViewById(R.id.nav_message_text);
        navProfileText = findViewById(R.id.nav_profile_text);
        
        // 设置点击事件
        navHome.setOnClickListener(v -> {
            selectNavItem(navHome);
            // 首页不需要跳转，因为当前就是首页
        });
        
        navMessage.setOnClickListener(v -> {
            selectNavItem(navMessage);
            // 跳转到Chat页面
            Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        
        navProfile.setOnClickListener(v -> {
            selectNavItem(navProfile);
            // 跳转到Profile页面
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
    }
    
    /**
     * 选中导航栏项目
     * @param navItem 要选中的导航项
     */
    private void selectNavItem(LinearLayout navItem) {
        // 如果已经选中，不做任何操作
        if (currentSelectedNav == navItem) {
            return;
        }
        
        // 取消之前选中的项
        if (currentSelectedNav != null) {
            currentSelectedNav.setSelected(false);
            
            // 找到对应的图标和文字，取消选中状态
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
        
        // 选中当前项
        navItem.setSelected(true);
        currentSelectedNav = navItem;
        
        // 找到对应的图标和文字，设置选中状态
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
        // 当从其他界面返回时，重新加载用户头像
        if (presenter != null) {
            presenter.loadUserProfile();
        }
    }

    @Override
    public void showProfilePhoto(Bitmap bitmap) {
        btnMyIcon.setImageBitmap(bitmap);
    }

    @Override
    public void showDefaultPhoto() {
        btnMyIcon.setImageResource(R.drawable.avatar_default);
    }

    @Override
    public void showError(String message) {
        Log.e(TAG, message);
        showDefaultPhoto();
    }
}
