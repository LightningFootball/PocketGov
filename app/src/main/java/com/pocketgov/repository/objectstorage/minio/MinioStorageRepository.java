package com.pocketgov.repository.objectstorage.minio;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;

import java.io.InputStream;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.errors.ErrorResponseException;

/**
 * MinIO-based object storage repository implementation
 *
 * @author Zerun Li @u8014096
 */
public class MinioStorageRepository implements ObjectStorageRepository {
    private final MinioClient client;
    private final String bucket;

    /**
     * Auto-loads from configuration without manual parameters
     */
    public MinioStorageRepository() {
        this.client = MinioClient.builder()
                .endpoint(MinioConfig.getEndpoint())
                .credentials(MinioConfig.getAccessKey(), MinioConfig.getSecretKey())
                .build();
        this.bucket = MinioConfig.getBucket();
    }

    @Override
    public ObjectFileInfo saveFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException {
        try {
            // 5MB is the default part size for MinIO
            // Should not be changed
            long partSize = 5 * 1024 * 1024; // 5MB
            Map<String, String> userMetadata = new HashMap<>();

            // All metadata keys use lowercase (MinIO standardizes keys to lowercase)
            userMetadata.put("filename", fileInfo.getName());
            userMetadata.put("createdtime", fileInfo.getCreatedTime().toString());
            userMetadata.put("version", String.valueOf(fileInfo.getVersion()));

            // Add user-defined metadata (all converted to lowercase)
            for (Map.Entry<String, String> entry : fileInfo.getMetadata().entrySet()) {
                userMetadata.put(entry.getKey().toLowerCase(), entry.getValue());
            }

            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(fileInfo.getUuid().toString())
                    .stream(content, fileInfo.getSize(), partSize)
                    .contentType(fileInfo.getFileType().getFileType())
                    .userMetadata(userMetadata)
                    .build());

            return fileInfo;
        } catch (io.minio.errors.ErrorResponseException e) {
            throw new ObjectStorageException("MinIO server returned error response: " + e.errorResponse().message(), e);
        } catch (io.minio.errors.InsufficientDataException e) {
            throw new ObjectStorageException("Insufficient data read from MinIO server, possibly network interruption", e);
        } catch (io.minio.errors.InternalException e) {
            throw new ObjectStorageException("MinIO client internal error: " + e.getMessage(), e);
        } catch (io.minio.errors.InvalidResponseException e) {
            throw new ObjectStorageException("MinIO server returned unexpected response: " + e.getMessage(), e);
        } catch (io.minio.errors.ServerException e) {
            throw new ObjectStorageException("MinIO server error: " + e.getMessage(), e);
        } catch (io.minio.errors.XmlParserException e) {
            throw new ObjectStorageException("Failed to parse MinIO XML response: " + e.getMessage(), e);
        } catch (java.io.IOException e) {
            throw new ObjectStorageException("IO exception while reading/writing file stream: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new ObjectStorageException("Failed to save file to MinIO: " + e.getMessage(), e);
        }
    }

    @Override
    public InputStream loadFile(UUID fileId) throws ObjectStorageException {
        try {
            return client.getObject(GetObjectArgs.builder()
                    .bucket(bucket)
                    .object(fileId.toString())
                    .build());
        } catch (io.minio.errors.ErrorResponseException e) {
            if (e.errorResponse().code().equals("NoSuchKey")) {
                throw new ObjectStorageException("File does not exist, ID: " + fileId, e);
            } else if (e.errorResponse().code().equals("NoSuchBucket")) {
                throw new ObjectStorageException("Bucket does not exist: " + bucket, e);
            } else {
                throw new ObjectStorageException("MinIO server error: " + e.errorResponse().message(), e);
            }
        } catch (io.minio.errors.InsufficientDataException e) {
            throw new ObjectStorageException("Insufficient data read from MinIO server, possibly network interruption", e);
        } catch (io.minio.errors.InternalException e) {
            throw new ObjectStorageException("MinIO client internal error: " + e.getMessage(), e);
        } catch (io.minio.errors.InvalidResponseException e) {
            throw new ObjectStorageException("MinIO server returned unexpected response: " + e.getMessage(), e);
        } catch (io.minio.errors.ServerException e) {
            throw new ObjectStorageException("MinIO server error: " + e.getMessage(), e);
        } catch (io.minio.errors.XmlParserException e) {
            throw new ObjectStorageException("Failed to parse MinIO XML response: " + e.getMessage(), e);
        } catch (java.io.IOException e) {
            throw new ObjectStorageException("IO exception while reading file stream: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new ObjectStorageException("Failed to load file from MinIO: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<ObjectFileInfo> getFileInfo(UUID fileId) throws ObjectStorageException {
        try {
            StatObjectResponse stat = client.statObject(StatObjectArgs.builder()
                    .bucket(bucket)
                    .object(fileId.toString())
                    .build());

            // Extract metadata from object status information (MinIO returns keys in lowercase)
            Map<String, String> metadata = new HashMap<>(stat.userMetadata());

            // Get basic metadata (using lowercase keys)
            String fileName = metadata.getOrDefault("filename", fileId.toString());

            // Get creation time
            Instant createdTime = null;
            String createdTimeStr = metadata.get("createdtime");
            if (createdTimeStr != null) {
                try {
                    createdTime = Instant.parse(createdTimeStr);
                } catch (Exception e) {
                    System.err.println("Failed to parse creation time: " + createdTimeStr + ", error: " + e.getMessage());
                }
            }

            // If no creation time, use current time as default
            if (createdTime == null) {
                createdTime = Instant.now();
                System.out.println("Using current time as default for creation time");
            }

            // Get version
            int version = 1; // Default version is 1
            String versionStr = metadata.get("version");
            if (versionStr != null) {
                try {
                    version = Integer.parseInt(versionStr);
                } catch (NumberFormatException e) {
                    System.err.println("Failed to parse version number: " + versionStr + ", using default value 1");
                }
            }

            // File type
            FileType fileType = getFileTypeFromMimeType(stat.contentType());

            ObjectFileInfo fileInfo = ObjectFileInfo.builder(
                            fileId,
                            fileName,
                            stat.size(),
                            fileType,
                            createdTime,
                            version)
                    .withModifiedTime(stat.lastModified().toInstant())
                    .withMetadata(metadata)
                    .build();

            return Optional.of(fileInfo);
        } catch (ErrorResponseException e) {
            if (e.errorResponse().code().equals("NoSuchKey")) {
                return Optional.empty();
            }
            throw new ObjectStorageException("Failed to get MinIO file information", e);
        } catch (Exception e) {
            throw new ObjectStorageException("Failed to get MinIO file information", e);
        }
    }

    @Override
    public boolean deleteFile(UUID fileId) throws ObjectStorageException {
        try {
            client.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket)
                    .object(fileId.toString())
                    .build());
            return true;
        } catch (Exception e) {
            throw new ObjectStorageException("Failed to delete file from MinIO", e);
        }
    }

    @Override
    public boolean fileExists(UUID fileId) throws ObjectStorageException {
        try {
            client.statObject(StatObjectArgs.builder()
                    .bucket(bucket)
                    .object(fileId.toString())
                    .build());
            return true;
        } catch (ErrorResponseException e) {
            if (e.errorResponse().code().equals("NoSuchKey")) {
                return false;
            }
            throw new ObjectStorageException("Failed to check if MinIO file exists", e);
        } catch (Exception e) {
            throw new ObjectStorageException("Failed to check if MinIO file exists", e);
        }
    }

    @Override
    public ObjectFileInfo updateFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException {
        ObjectFileInfo existingFileInfo = getFileInfo(fileInfo.getUuid()).orElseThrow(() -> new ObjectStorageException("File does not exist, cannot update"));
        saveFile(fileInfo, content);
        updateMetadata(fileInfo.getUuid(), fileInfo.getMetadata());
        return existingFileInfo;
    }

    @Override
    public ObjectFileInfo updateMetadata(UUID fileId, Map<String, String> metadata) throws ObjectStorageException {
        try {
            // Get existing file information
            Optional<ObjectFileInfo> existingFileOpt = getFileInfo(fileId);
            if (!existingFileOpt.isPresent()) {
                throw new ObjectStorageException("File does not exist, cannot update metadata");
            }

            ObjectFileInfo existingFile = existingFileOpt.get();

            // MinIO doesn't support direct metadata updates, need to copy the object
            // Download content from the original object
            try (InputStream content = loadFile(fileId)) {
                // Create file info with new metadata
                Map<String, String> newMetadata = new HashMap<>(existingFile.getMetadata());
                newMetadata.putAll(metadata);

                ObjectFileInfo updatedFileInfo = ObjectFileInfo.builder(
                                existingFile.getUuid(),
                                existingFile.getName(),
                                existingFile.getSize(),
                                existingFile.getFileType(),
                                existingFile.getCreatedTime(),
                                existingFile.getVersion())
                        .withModifiedTime(Instant.now())
                        .withMetadata(newMetadata)
                        .build();

                // Save the updated object
                return saveFile(updatedFileInfo, content);
            }
        } catch (ObjectStorageException e) {
            throw e;
        } catch (Exception e) {
            throw new ObjectStorageException("Failed to update MinIO file metadata", e);
        }
    }

    // Get FileType enum from MIME type
    private FileType getFileTypeFromMimeType(String mimeType) {
        for (FileType type : FileType.values()) {
            if (type.getFileType().equals(mimeType)) {
                return type;
            }
        }
        // Default to TXT type
        return FileType.TXT;
    }
}