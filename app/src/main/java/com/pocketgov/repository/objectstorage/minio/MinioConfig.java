package com.pocketgov.repository.objectstorage.minio;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * MinioConfig Android version, provides MinIO configuration management
 *
 * @author Zerun Li @u8014096
 */
public class MinioConfig {
    private static final String PREFS_NAME = "minio_config";
    private static final String KEY_ENDPOINT = "endpoint";
    private static final String KEY_ACCESS_KEY = "accessKey";
    private static final String KEY_SECRET_KEY = "secretKey";
    private static final String KEY_BUCKET = "bucket";

    // Default values (development environment configuration)
    private static final String DEFAULT_ENDPOINT = "https://s3.govease.zelanhome.com";
    private static final String DEFAULT_ACCESS_KEY = "govease";
    private static final String DEFAULT_SECRET_KEY = "goveaseAdmin";
    private static final String DEFAULT_BUCKET = "testbucket";

    private static SharedPreferences prefs;

    public static void initialize(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getEndpoint() {
        validateInitialization();
        return prefs.getString(KEY_ENDPOINT, DEFAULT_ENDPOINT);
    }

    public static String getAccessKey() {
        validateInitialization();
        return prefs.getString(KEY_ACCESS_KEY, DEFAULT_ACCESS_KEY);
    }

    public static String getSecretKey() {
        validateInitialization();
        return prefs.getString(KEY_SECRET_KEY, DEFAULT_SECRET_KEY);
    }

    public static String getBucket() {
        validateInitialization();
        return prefs.getString(KEY_BUCKET, DEFAULT_BUCKET);
    }

    // Methods for updating configuration (can be used in application settings)
    public static void updateConfiguration(String endpoint, String accessKey,
                                           String secretKey, String bucket) {
        validateInitialization();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_ENDPOINT, endpoint);
        editor.putString(KEY_ACCESS_KEY, accessKey);
        editor.putString(KEY_SECRET_KEY, secretKey);
        editor.putString(KEY_BUCKET, bucket);
        editor.apply();
    }

    private static void validateInitialization() {
        if (prefs == null) {
            throw new IllegalStateException("MinioConfig is not initialized. Please call initialize(Context) method first");
        }
    }
}