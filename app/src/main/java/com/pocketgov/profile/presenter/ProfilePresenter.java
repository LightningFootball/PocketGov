package com.pocketgov.profile.presenter;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.R;
import com.pocketgov.profile.ProfileContract;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.FileType;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.util.IdGenerator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class ProfilePresenter implements ProfileContract.Presenter {
    private static final String TAG = "ProfilePresenter";
    
    private final ProfileContract.View view;
    private final User user;
    private final StoragePresenter storagePresenter;
    private Authentication authentication;
    private Bitmap cachedProfilePhoto; // 新增：用于缓存头像的bitmap

    public ProfilePresenter(ProfileContract.View view, User user, StoragePresenter storagePresenter) {
        this.view = view;
        this.user = user;
        this.storagePresenter = storagePresenter;
        // 创建Authentication实例
        this.authentication = new Authentication(storagePresenter);
        this.authentication.initialize();
    }

    @Override
    public void loadUserProfile() {
        view.showUsername(user.getUsername());
        
        // 如果缓存中已有头像，直接使用缓存
        if (cachedProfilePhoto != null) {
            view.showProfilePhoto(cachedProfilePhoto);
            return;
        }
        
        Optional<InputStream> photoStreamOptional = user.getUserPhotoStream(storagePresenter);
        if (photoStreamOptional.isPresent()) {
            try (InputStream inputStream = photoStreamOptional.get()) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                if (bitmap != null) {
                    // 缓存解码后的bitmap
                    cachedProfilePhoto = bitmap;
                    view.showProfilePhoto(bitmap);
                } else {
                    view.showError("Failed to decode bitmap from stream for user: " + user.getUsername());
                    view.showDefaultPhoto();
                }
            } catch (Exception e) {
                view.showError("Error loading profile photo for user: " + user.getUsername() + ", " + e.getMessage());
                view.showDefaultPhoto();
            }
        } else {
            view.showDefaultPhoto();
        }
    }

    @Override
    public void onProfilePhotoClicked() {
        // 使用已缓存的头像或默认头像
        view.openFullScreenPhoto(R.drawable.avatar_default);
    }
    
    /**
     * 获取缓存的头像Bitmap
     * @return 缓存的头像Bitmap，如果没有则返回null
     */
    public Bitmap getCachedProfilePhoto() {
        return cachedProfilePhoto;
    }
    
    @Override
    public void uploadProfilePhoto(Uri imageUri) {
        try {
            // 获取标准化的头像文件名
            String fileName = user.getUsername() + "_avatar";
            
            // 使用文件名生成固定的UUID
            UUID photoUuid = IdGenerator.generateNameBasedUuid(fileName);
            
            // 从Uri获取InputStream
            ContentResolver contentResolver = ((android.content.Context) view).getContentResolver();
            InputStream inputStream = contentResolver.openInputStream(imageUri);
            
            if (inputStream == null) {
                handlePhotoUploadResult(false, "无法读取所选图片");
                return;
            }
            
            // 将图片压缩为JPEG格式
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();
            
            if (bitmap == null) {
                handlePhotoUploadResult(false, "无法解码所选图片");
                return;
            }
            
            // 上传前缓存bitmap
            cachedProfilePhoto = bitmap;
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos);
            byte[] imageData = baos.toByteArray();
            ByteArrayInputStream bais = new ByteArrayInputStream(imageData);
            
            // 创建元数据，确保包含ObjectFileInfo必需的字段
            Map<String, String> metadata = new HashMap<>();
            // 统一使用小写键名
            metadata.put("filename", fileName);
            metadata.put("createdtime", Instant.now().toString());
            metadata.put("version", "1");
            metadata.put("username", user.getUsername());
            metadata.put("filetype", "avatar");
            
            // 创建ObjectFileInfo对象
            ObjectFileInfo fileInfo = ObjectFileInfo.builder(
                    photoUuid,
                    fileName,
                    imageData.length,
                    FileType.JPEG,
                    Instant.now(), // createdTime必须非空
                    1)            // version必须大于0
                    .withMetadata(metadata)
                    .build();
            
            // 创建存储请求
            StorageRequest<InputStream> uploadRequest = new StorageRequest.Builder<InputStream>()
                    .operationType(OperationType.WRITE)
                    .storageType(StorageType.UNSTRUCTURED)
                    .uuid(photoUuid)
                    .data(bais)
                    .fileInfo(fileInfo)
                    .build();
            
            // 执行上传请求
            StorageResponse<InputStream> response = storagePresenter.executeRequest(uploadRequest);
            
            if (response.isSuccess()) {
                // 更新用户对象中的头像UUID
                updateUserPhotoUuid(photoUuid);
                handlePhotoUploadResult(true, "头像上传成功");
            } else {
                handlePhotoUploadResult(false, "头像上传失败: " + response.getMessage());
            }
            
        } catch (Exception e) {
            Log.e(TAG, "上传头像时发生异常", e);
            handlePhotoUploadResult(false, "上传头像时发生错误: " + e.getMessage());
        }
    }
    
    @Override
    public void handlePhotoUploadResult(boolean success, String message) {
        if (success) {
            view.refreshUserPhoto();
        }
        view.showToast(message);
    }
    
    /**
     * 更新用户对象中的头像UUID，并保存到存储
     * 
     * @param photoUuid 新的头像UUID
     */
    private void updateUserPhotoUuid(UUID photoUuid) {
        try {
            // 1. 查找用户
            Optional<User> foundUser = authentication.findUserByUsername(user.getUsername());
            if (!foundUser.isPresent()) {
                Log.e(TAG, "未找到用户: " + user.getUsername());
                return;
            }
            
            // 2. 更新用户头像UUID
            User updatedUser = foundUser.get();
            updatedUser.setPhotoUuid(photoUuid);
            
            // 3. 保存更新后的用户信息
            boolean success = authentication.updateUser(updatedUser);
            
            if (success) {
                Log.d(TAG, "用户 " + user.getUsername() + " 的头像UUID已更新为: " + photoUuid);
                
                // 同时更新当前user对象，以便在当前会话中显示新头像
                user.setPhotoUuid(photoUuid);
            } else {
                Log.e(TAG, "保存用户信息失败: " + user.getUsername());
            }
        } catch (Exception e) {
            Log.e(TAG, "更新用户头像时发生异常", e);
        }
    }
    
    /**
     * 从Uri获取文件名
     */
    private String getFileName(Uri uri, ContentResolver contentResolver) {
        try {
            String scheme = uri.getScheme();
            if (scheme.equals("content")) {
                String[] projection = {MediaStore.Images.ImageColumns.DISPLAY_NAME};
                android.database.Cursor cursor = contentResolver.query(uri, projection, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.DISPLAY_NAME);
                    String fileName = cursor.getString(columnIndex);
                    cursor.close();
                    return fileName;
                }
            } else if (scheme.equals("file")) {
                return uri.getLastPathSegment();
            }
        } catch (Exception e) {
            Log.e(TAG, "获取文件名失败", e);
        }
        return null;
    }
} 