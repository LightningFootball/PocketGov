package com.pocketgov;

import android.app.Application;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.StrictMode;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import com.google.android.material.color.DynamicColors;
import com.pocketgov.authentication.utils.AuthTestDataUtil;
import com.pocketgov.passport.PassportContract;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.passport.presenter.PassportPresenter;
import com.pocketgov.repository.datastructured.file.FileStorageConfig;
import com.pocketgov.repository.objectstorage.local.LocalStorageConfig;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.search.SearchContract;
import com.pocketgov.search.model.engine.SearchEngineFactory;
import com.pocketgov.search.presenter.SearchPresenter;
import com.pocketgov.storage.config.StorageConfig;
import com.pocketgov.storage.presenter.StoragePresenter;

import com.pocketgov.storage.presenter.StorageContract;

import java.util.List;

/**
 * PocketGovApp is the main application class for the PocketGov project.
 * It provides a global StoragePresenter instance that can be accessed throughout the application.
 * 
 * @author Zerun Li @u8014096
 * @author Junling Yu @u8013765
 */
public class PocketGovApp extends Application {
    // Make StoragePresenter accessible globally via Application instance
    private StoragePresenter storagePresenterInstance;


    @Override
    public void onCreate() {
        super.onCreate();

        // 启用Material You的动态颜色功能（莫奈系统）
        // 在Android 12+设备上自动应用动态颜色
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            DynamicColors.applyToActivitiesIfAvailable(this);
        }

        // Global settings
        // Suppress NetworkOnMainThreadException error, because the project is not focused on this.
        StrictMode.ThreadPolicy oldPolicy = StrictMode.getThreadPolicy();

        // Create a new policy that allows network operations
        StrictMode.ThreadPolicy newPolicy = new StrictMode.ThreadPolicy.Builder(oldPolicy)
                .permitNetwork() // Allow network operations on the main thread
                .build();

        // Apply the new policy
        StrictMode.setThreadPolicy(newPolicy);


        // Initialize the StorageConfig instance
        StorageConfig.initialize(getApplicationContext());

        // Initialize the Structured storage instance
        FileStorageConfig.initialize(getApplicationContext());

        // Initialize the Object storage instance
        LocalStorageConfig.initialize(getApplicationContext());
        MinioConfig.initialize(getApplicationContext());

        
        // Initialize the shared StoragePresenter instance
        storagePresenterInstance = new StoragePresenter<>();
    }

    /**
     * Provides access to the shared StoragePresenter instance.
     *
     * @return The shared StoragePresenter instance.
     */
    public StoragePresenter getStoragePresenterInstance() {
        return storagePresenterInstance;
    }

}
