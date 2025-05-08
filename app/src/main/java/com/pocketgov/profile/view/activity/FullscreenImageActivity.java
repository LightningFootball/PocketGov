package com.pocketgov.profile.view.activity;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.profile.ProfileContract;
import com.pocketgov.profile.presenter.ProfilePresenter;
import com.pocketgov.storage.presenter.StoragePresenter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class FullscreenImageActivity extends AppCompatActivity implements ProfileContract.View {

    public static final int REQUEST_PHOTO_UPLOAD = 200;
    private static final int REQUEST_CODE_PICK_IMAGE = 101;
    
    private ImageView imageView;
    private int imageResId;
    private User user;
    private ProfilePresenter profilePresenter;
    private boolean photoChanged = false;

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fullscreen_image);

        imageView = findViewById(R.id.fullscreen_image);
        Button saveBtn = findViewById(R.id.btn_save_image);
        Button uploadBtn = findViewById(R.id.btn_upload_photo);

        // 注册图片选择结果处理器
        imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    // 如果用户选择了图片
                    if (profilePresenter != null) {
                        profilePresenter.uploadProfilePhoto(uri);
                    } else {
                        Toast.makeText(this, "无法上传图片：ProfilePresenter 未初始化", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        );

        // 接收传递过来的参数
        imageResId = getIntent().getIntExtra("imageResId", -1);
        user = (User) getIntent().getSerializableExtra("user");
        
        // 创建自己的 ProfilePresenter 实例
        if (user != null) {
            StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
            profilePresenter = new ProfilePresenter(this, user, storagePresenter);
            
            // 尝试加载用户头像（会同时加载到缓存）
            profilePresenter.loadUserProfile();
        }
        
        // 检查是否有缓存的头像，优先显示缓存的头像
        if (profilePresenter != null && profilePresenter.getCachedProfilePhoto() != null) {
            imageView.setImageBitmap(profilePresenter.getCachedProfilePhoto());
        } else if (imageResId != -1) {
            // 如果没有缓存，则使用传入的资源ID
            imageView.setImageResource(imageResId);
        }

        saveBtn.setOnClickListener(v -> saveImageToGallery());
        
        uploadBtn.setOnClickListener(v -> {
            // 打开系统图库选择图片
            imagePickerLauncher.launch("image/*");
        });
    }
    
    @Override
    public void finish() {
        // 设置结果
        Intent resultIntent = new Intent();
        resultIntent.putExtra("photo_changed", photoChanged);
        setResult(RESULT_OK, resultIntent);
        super.finish();
    }

    private void saveImageToGallery() {
        Bitmap bitmap;
        
        // 优先使用缓存的头像保存到图库
        if (profilePresenter != null && profilePresenter.getCachedProfilePhoto() != null) {
            bitmap = profilePresenter.getCachedProfilePhoto();
        } else {
            bitmap = BitmapFactory.decodeResource(getResources(), imageResId);
        }

        String filename = "pocketgov_avatar_" + System.currentTimeMillis() + ".jpg";
        OutputStream fos;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PocketGov");

                ContentResolver resolver = getContentResolver();
                Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

                fos = resolver.openOutputStream(imageUri);
            } else {
                File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "PocketGov");
                if (!directory.exists()) {
                    directory.mkdirs();
                }
                File file = new File(directory, filename);
                fos = new FileOutputStream(file);
                sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file)));
            }

            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.flush();
            fos.close();

            Toast.makeText(this, "已保存到图库", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "保存失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    // 实现 ProfileContract.View 接口的方法
    @Override
    public void showUsername(String username) {
        // 不需要实现
    }

    @Override
    public void showProfilePhoto(Bitmap bitmap) {
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        }
    }

    @Override
    public void showDefaultPhoto() {
        imageView.setImageResource(R.drawable.avatar_default);
    }

    @Override
    public void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void openFullScreenPhoto(int imageResId) {
        // 不需要实现，已经在全屏模式
    }

    @Override
    public void openPhotoChooser() {
        // 由 uploadBtn 按钮点击事件处理
    }

    @Override
    public void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void refreshUserPhoto() {
        photoChanged = true;
        if (profilePresenter != null) {
            profilePresenter.loadUserProfile();
        }
    }
}
