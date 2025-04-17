package pocketgov.data;

import pocketgov.model.FileInfo;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * File Storage Repository Interface
 *
 * @author Zerun Li
 */
public interface FileRepository {
    /**
     * Upload file to storage
     *
     * @param key The unique identifier for the file
     * @param stream The input stream of the file to be uploaded
     * @param metadata Additional metadata for the file
     * @return FileInfo object containing information about the uploaded file
     * @throws Exception if an error occurs during the upload process
     */
    FileInfo uploadFile(String key, InputStream stream, Map<String, String> metadata) throws Exception;

    /**
     * Download file
     *
     * @param key The unique identifier for the file
     * @return InputStream of the downloaded file
     * @throws Exception if an error occurs during the download process
     */
    InputStream downloadFile(String key) throws Exception;

    /**
     * Delete file
     *
     * @param key The unique identifier for the file
     * @return true if the file was successfully deleted, false otherwise
     * @throws Exception if an error occurs during the deletion process
     */
    boolean deleteFile(String key) throws Exception;

    /**
     * Update file content (supports version control)
     *
     * @param key The unique identifier for the file
     * @param stream The input stream of the new file content
     * @param metadata Additional metadata for the file
     * @return FileInfo object containing information about the updated file
     * @throws Exception if an error occurs during the update process
     */
    FileInfo updateFile(String key, InputStream stream, Map<String, String> metadata) throws Exception;

    /**
     * Get list of file information
     *
     * @param prefix The prefix to filter files
     * @return List of FileInfo objects containing information about the files
     * @throws Exception if an error occurs during the retrieval process
     */
    List<FileInfo> listFiles(String prefix) throws Exception;

    /**
     * Get information for a single file
     *
     * @param key The unique identifier for the file
     * @return FileInfo object containing information about the file
     * @throws Exception if an error occurs during the retrieval process
     */
    FileInfo getFileInfo(String key) throws Exception;

    /**
     * Check if file exists in storage
     *
     * @param key The unique identifier for the file
     * @return true if the file exists, false otherwise
     * @throws Exception if an error occurs during the check process

     */
    boolean fileExists(String key) throws Exception;
}