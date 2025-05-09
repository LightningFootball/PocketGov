package com.pocketgov.main;

import android.graphics.Bitmap;

/**
 * 契约类定义了View和Presenter之间的交互接口
 */
public interface HomeContract {
    /**
     * View接口，定义UI相关的操作，由Activity实现
     */
    interface View {
        void showProfilePhoto(Bitmap bitmap);
        void showDefaultPhoto();
        void showError(String message);
    }

    /**
     * Presenter接口，定义业务逻辑相关的操作，由HomePresenter实现
     */
    interface Presenter {
        void loadUserProfile();
        void onProfilePhotoClicked();
    }
} 