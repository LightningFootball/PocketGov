package com.pocketgov;

import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.os.StrictMode;

import androidx.appcompat.app.AppCompatActivity;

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

public class PocketGovApp extends Application {
    private PassportContract.Presenter passportPresenter;
    private SearchContract.Presenter<PassportInfo> searchPresenter;
    // Make StoragePresenter accessible globally via Application instance
    private StoragePresenter storagePresenterInstance;


    @Override
    public void onCreate() {
        super.onCreate();

        // 全局设置
        // 抑制NetworkOnMainThreadException报错，因为项目重点不在于此。
        StrictMode.ThreadPolicy oldPolicy = StrictMode.getThreadPolicy();

        // 创建一个新的策略，允许网络操作
        StrictMode.ThreadPolicy newPolicy = new StrictMode.ThreadPolicy.Builder(oldPolicy)
                .permitNetwork() // 允许在主线程执行网络操作
                .build();

        // 应用新的策略
        StrictMode.setThreadPolicy(newPolicy);

        // Storage initialization
        StorageConfig.initialize(getApplicationContext());
        // Structured storage initialization
        FileStorageConfig.initialize(getApplicationContext());
        // Object storage initialization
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
