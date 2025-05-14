package com.pocketgov.repository.objectstorage.local;

import android.content.Context;
import java.io.File;

/**
 * 本地存储配置类，提供安卓应用本地存储的路径配置
 *
 * @author Zerun Li @u8014096
 */
public class LocalStorageConfig {
    private static Context applicationContext;
    private static File baseDirectory;
    private static File cacheDirectory;

    // 初始化方法，应在应用启动时调用
    public static void initialize(Context context) {
        applicationContext = context.getApplicationContext();
        baseDirectory = applicationContext.getFilesDir();
        cacheDirectory = applicationContext.getCacheDir();
    }

    public static File getBaseDirectory() {
        validateInitialization();
        return baseDirectory;
    }

    public static File getCacheDirectory() {
        validateInitialization();
        return cacheDirectory;
    }

    // 获取特定文件类型的存储目录
    public static File getDirectoryForType(String type) {
        File typeDir = new File(baseDirectory, type);
        if (!typeDir.exists()) {
            typeDir.mkdirs();
        }
        return typeDir;
    }

    private static void validateInitialization() {
        if (applicationContext == null) {
            throw new IllegalStateException("LocalStorageConfig 未初始化。请先调用 initialize(Context) 方法");
        }
    }
}