package com.pocketgov;

import android.app.Application;
import android.os.Build;
import android.os.StrictMode;

import com.google.android.material.color.DynamicColors;
import com.pocketgov.init.DataInitializer;
import com.pocketgov.repository.datastructured.file.FileStorageConfig;
import com.pocketgov.repository.objectstorage.local.LocalStorageConfig;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.storage.config.StorageConfig;
import com.pocketgov.storage.presenter.StoragePresenter;

/**
 * PocketGovApp is the main application class for the PocketGov project.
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

        // Using Monet color scheme concept
        // If the device is running Android 12 (API 31) or higher
        // Apply dynamic color theme to all activities
        // API level 31 and above use Material 3
        // API level 30 and below use Material You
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


        // Provides a global StoragePresenter instance that can be accessed throughout the application.
        // Initialize the StorageConfig instance
        StorageConfig.initialize(getApplicationContext());

        // Initialize the Structured storage instance
        FileStorageConfig.initialize(getApplicationContext());

        // Initialize the Object storage instance
        LocalStorageConfig.initialize(getApplicationContext());
        
        MinioConfig.initialize(getApplicationContext());
        MinioConfig.updateConfiguration("https://s3.govease.zelanhome.com", "govease", "goveaseAdmin", "pocketgov-production-bucket");


        // Initialize the shared StoragePresenter instance
        storagePresenterInstance = new StoragePresenter<>();

        DataInitializer.initializeAllData(storagePresenterInstance);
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
