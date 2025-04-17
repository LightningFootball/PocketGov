package pocketgov.data;

import java.io.InputStream;
import java.util.Map;
import java.util.UUID;

import pocketgov.model.FileInfo;
import pocketgov.model.FileType;

/**
 * File Storage Repository Interface
 *
 * @author Zerun Li
 */
public interface FileRepository {
    /**
     * Upload file to storage
     *
     * @param id The unique identifier for the file
     * @param stream The input stream of the file to be uploaded
     * @param metadata Additional metadata for the file
     * @return FileInfo object containing information about the uploaded file
     * @throws Exception if an error occurs during the upload process
     */
    void uploadFile(UUID id, InputStream stream, Map<String, String> metadata) throws Exception;

    /**
     * Download file
     *
     * @param id The unique identifier for the file
     * @return InputStream of the downloaded file
     * @throws Exception if an error occurs during the download process
     */
    InputStream downloadFile(UUID id) throws Exception;

    /**
     * Delete file
     *
     * @param id The unique identifier for the file
     * @return true if the file was successfully deleted, false otherwise
     * @throws Exception if an error occurs during the deletion process
     */
    boolean deleteFile(UUID id) throws Exception;

    /**
     * Update file content (supports version control)
     *
     * @param id The unique identifier for the file
     * @param stream The input stream of the new file content
     * @param metadata Additional metadata for the file
     * @return FileInfo object containing information about the updated file
     * @throws Exception if an error occurs during the update process
     */
    void updateFile(UUID id, InputStream stream, Map<String, String> metadata) throws Exception;

    /**
     * Check if file exists in storage
     *
     * @param id The unique identifier for the file
     * @return true if the file exists, false otherwise
     * @throws Exception if an error occurs during the check process

     */
    boolean fileExists(UUID id) throws Exception;
}