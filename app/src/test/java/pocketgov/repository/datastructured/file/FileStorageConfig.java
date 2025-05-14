package pocketgov.repository.datastructured.file;

import java.io.File;

import com.pocketgov.repository.FileType;

/**
 * 测试环境下的FileStorageConfig类
 * 供测试环境使用，与生产环境的FileStorageConfig不同
 *
 * @author 测试团队
 */
public class FileStorageConfig {
    private static File dataDirectory;
    private static FileType defaultFileType = FileType.JSON;

    /**
     * 设置默认文件类型
     * 
     * @param fileType 文件类型
     */
    public void setDefaultFileType(FileType fileType) {
        defaultFileType = fileType;
    }

    /**
     * 设置数据存储根目录
     * 
     * @param rootPath 根目录路径
     */
    public void setDataDirectory(String rootPath) {
        dataDirectory = new File(rootPath);
        if (!dataDirectory.exists()) {
            dataDirectory.mkdirs();
        }
    }

    /**
     * 获取数据存储根目录
     * 
     * @return 数据存储根目录
     */
    public static File getDataDirectory() {
        validateInitialization();
        return dataDirectory;
    }

    /**
     * 获取默认文件类型
     * 
     * @return 默认文件类型
     */
    public static FileType getDefaultFileType() {
        return defaultFileType;
    }

    /**
     * 根据UUID获取对应的文件
     * 
     * @param fileId 文件UUID
     * @return 对应的文件对象
     */
    public static File getFileForId(java.util.UUID fileId) {
        validateInitialization();
        String extension = ".json";
        if (defaultFileType == FileType.XML) {
            extension = ".xml";
        }
        return new File(dataDirectory, fileId.toString() + extension);
    }

    /**
     * 验证是否初始化
     */
    private static void validateInitialization() {
        if (dataDirectory == null) {
            throw new IllegalStateException("FileStorageConfig未初始化。请先调用setDataDirectory方法");
        }
    }
} 