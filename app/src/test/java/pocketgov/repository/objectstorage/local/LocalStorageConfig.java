package pocketgov.repository.objectstorage.local;

import java.io.File;

/**
 * 测试环境下的LocalStorageConfig类
 * 供测试环境使用，与生产环境的LocalStorageConfig不同
 *
 * @author 测试团队
 */
public class LocalStorageConfig {
    private static File baseDirectory;
    private static File cacheDirectory;

    public void setRootDirectory(String rootPath) {
        baseDirectory = new File(rootPath);
        cacheDirectory = new File(rootPath, "cache");
        if (!cacheDirectory.exists()) {
            cacheDirectory.mkdirs();
        }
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
        if (baseDirectory == null) {
            throw new IllegalStateException("LocalStorageConfig 未初始化。请先调用 setRootDirectory 方法");
        }
    }
} 