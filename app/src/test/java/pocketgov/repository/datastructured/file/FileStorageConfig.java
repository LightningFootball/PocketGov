package pocketgov.repository.datastructured.file;

import java.io.File;

import com.pocketgov.repository.FileType;

/**
 * FileStorageConfig class for the test environment
 * Used in the test environment, different from the production FileStorageConfig
 *
 * @author Zerun Li
 */
public class FileStorageConfig {
    private static File dataDirectory;
    private static FileType defaultFileType = FileType.JSON;

    /**
     * Sets the default file type
     * 
     * @param fileType The file type
     */
    public void setDefaultFileType(FileType fileType) {
        defaultFileType = fileType;
    }

    /**
     * Sets the root directory for data storage
     * 
     * @param rootPath The root directory path
     */
    public void setDataDirectory(String rootPath) {
        dataDirectory = new File(rootPath);
        if (!dataDirectory.exists()) {
            dataDirectory.mkdirs();
        }
    }

    /**
     * Gets the root directory for data storage
     * 
     * @return The root directory for data storage
     */
    public static File getDataDirectory() {
        validateInitialization();
        return dataDirectory;
    }

    /**
     * Gets the default file type
     * 
     * @return The default file type
     */
    public static FileType getDefaultFileType() {
        return defaultFileType;
    }

    /**
     * Gets the file corresponding to the UUID
     * 
     * @param fileId The file UUID
     * @return The corresponding file object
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
     * Validates initialization
     */
    private static void validateInitialization() {
        if (dataDirectory == null) {
            throw new IllegalStateException("FileStorageConfig is not initialized. Call setDataDirectory method first.");
        }
    }
} 