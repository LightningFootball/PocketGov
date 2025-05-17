package com.pocketgov.repository.objectstorage.common;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Object storage repository interface defining core operations for object storage
 * <p>
 * This interface provides a unified abstraction for all object storage implementations
 *
 * @author Zerun Li @u8014096
 */
public interface ObjectStorageRepository {

    /**
     * Save a file to object storage
     *
     * @param fileInfo File information object
     * @param content  File content stream
     * @return File information of the successfully saved file
     * @throws ObjectStorageException Storage operation exception
     */
    ObjectFileInfo saveFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException;

    /**
     * Load file content
     *
     * @param fileId File ID
     * @return File content stream
     * @throws ObjectStorageException Storage operation exception
     */
    InputStream loadFile(UUID fileId) throws ObjectStorageException;

    /**
     * Get file information
     *
     * @param fileId File ID
     * @return File information object, or empty Optional if it doesn't exist
     * @throws ObjectStorageException Storage operation exception
     */
    Optional<ObjectFileInfo> getFileInfo(UUID fileId) throws ObjectStorageException;

    /**
     * Delete a file
     *
     * @param fileId File ID
     * @return Whether deletion was successful
     * @throws ObjectStorageException Storage operation exception
     */
    boolean deleteFile(UUID fileId) throws ObjectStorageException;

    /**
     * Check if a file exists
     *
     * @param fileId File ID
     * @return Whether the file exists
     * @throws ObjectStorageException Storage operation exception
     */
    boolean fileExists(UUID fileId) throws ObjectStorageException;

    /**
     * Update file content
     *
     * @param fileInfo Updated file information
     * @param content  Updated file content stream
     * @return Updated file information
     * @throws ObjectStorageException Storage operation exception
     */
    ObjectFileInfo updateFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException;

    /**
     * Update file metadata
     *
     * @param fileId   File ID
     * @param metadata Metadata to update
     * @return Updated file information
     * @throws ObjectStorageException Storage operation exception
     */
    ObjectFileInfo updateMetadata(UUID fileId, Map<String, String> metadata) throws ObjectStorageException;
}