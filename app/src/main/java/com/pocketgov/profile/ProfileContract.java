package com.pocketgov.profile;

import android.graphics.Bitmap;
import android.net.Uri;

/**
 * 契约类定义了View和Presenter之间的交互接口
 */
public interface ProfileContract {
    /**
     * View接口，定义UI相关的操作，由Activity实现
     */
    interface View {
        void showUsername(String username);
        void showProfilePhoto(Bitmap bitmap);
        void showDefaultPhoto();
        void showError(String message);
        void openFullScreenPhoto(int imageResId);
        void openPhotoChooser();
        void showToast(String message);
        void refreshUserPhoto();
    }

    /**
     * Presenter接口，定义业务逻辑相关的操作，由ProfilePresenter实现
     */
    interface Presenter {
        void loadUserProfile();
        void onProfilePhotoClicked();
        void uploadProfilePhoto(Uri imageUri);
        void handlePhotoUploadResult(boolean success, String message);
    }
} 