package com.pocketgov;

import android.app.Application;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.pocketgov.passport.PassportContract;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.passport.presenter.PassportPresenter;
import com.pocketgov.repository.datastructured.file.FileStorageConfig;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.search.SearchContract;
import com.pocketgov.search.model.engine.SearchEngineFactory;
import com.pocketgov.search.presenter.SearchPresenter;
import com.pocketgov.storage.config.StorageConfig;
import com.pocketgov.storage.presenter.StoragePresenter;

import java.util.List;

public class PocketGovApp extends Application {
    private PassportContract.Presenter passportPresenter;
    private SearchContract.Presenter<PassportInfo> searchPresenter;
    private StoragePresenter<List<PassportInfo>> storagePresenter;


    @Override
    public void onCreate() {
        super.onCreate();

        // Storage initialization
        StorageConfig.initialize(getApplicationContext());
        FileStorageConfig.initialize(getApplicationContext());
        MinioConfig.initialize(getApplicationContext());

    }

}
