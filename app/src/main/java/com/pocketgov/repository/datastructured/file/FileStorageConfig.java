// FileStorageConfig.java 的修改
package com.pocketgov.repository.datastructured.file;

import android.content.Context;

import com.pocketgov.repository.objectstorage.local.LocalStorageConfig;

import java.io.File;
import java.util.UUID;

/**
 * JSON文件存储配置类
 * 提供结构化数据文件存储相关的配置和路径管理
 */
public class FileStorageConfig {
    private static Context applicationContext;
    private static File dataDirectory;

    // 文件夹名称常量
    private static final String STRUCTURED_DATA_DIR = "structured_data";

    /**
     * 初始化配置
     * @param context 应用上下文
     */
    public static void initialize(Context context) {
        applicationContext = context.getApplicationContext();

        // 确保LocalStorageConfig已初始化
        try {
            LocalStorageConfig.getBaseDirectory();
        } catch (IllegalStateException e) {
            LocalStorageConfig.initialize(applicationContext);
        }

        // 在应用文件目录下创建结构化数据目录
        dataDirectory = new File(LocalStorageConfig.getBaseDirectory(), STRUCTURED_DATA_DIR);
        if (!dataDirectory.exists()) {
            dataDirectory.mkdirs();
        }
    }

    /**
     * 获取应用上下文
     * @return 应用上下文
     */
    public static Context getContext() {
        validateInitialization();
        return applicationContext;
    }

    /**
     * 获取结构化数据存储的根目录
     * @return 存储目录
     */
    public static File getDataDirectory() {
        validateInitialization();
        return dataDirectory;
    }

    /**
     * 根据UUID获取文件路径
     * @param fileId 文件UUID
     * @return 对应的文件路径
     */
    public static File getFileForId(UUID fileId) {
        validateInitialization();
        return new File(dataDirectory, fileId.toString() + ".json");
    }

    /**
     * 检查配置是否初始化
     */
    private static void validateInitialization() {
        if (applicationContext == null) {
            throw new IllegalStateException("FileStorageConfig 未初始化。请先调用 initialize(Context) 方法");
        }
    }
}