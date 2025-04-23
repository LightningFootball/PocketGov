package com.pocketgov.data;

    import com.pocketgov.model.FileType;

    import com.pocketgov.config.MinioConfig;
    import io.minio.MinioClient;
    import io.minio.PutObjectArgs;
    import io.minio.GetObjectArgs;
    import io.minio.RemoveObjectArgs;
    import io.minio.StatObjectArgs;

    import java.io.InputStream;
    import java.util.*;

    /**
     * File repository implementation based on MinIO
     *
     * @author Zerun Li
     */
    public class MinioFileRepository implements FileRepository {
        private final MinioClient client;
        private final String bucket;

        /**
         * No need to pass parameters manually, automatically loads from configuration
         */
        public MinioFileRepository() {
            this.client = MinioClient.builder()
                    .endpoint(MinioConfig.getEndpoint())
                    .credentials(MinioConfig.getAccessKey(), MinioConfig.getSecretKey())
                    .build();
            this.bucket = MinioConfig.getBucket();
        }

        @Override
        public void uploadFile(UUID id, InputStream stream, Map<String, String> metadata) throws Exception {
            long partSize = 5 * 1024 * 1024; // 5MB
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(id.toString())
                    .stream(stream, -1, partSize)
                    .headers(metadata)
                    .build());
        }

        @Override
        public InputStream downloadFile(UUID id) throws Exception {
            return client.getObject(GetObjectArgs.builder()
                    .bucket(bucket)
                    .object(id.toString())
                    .build());
        }

        @Override
        public boolean deleteFile(UUID id) throws Exception {
            client.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket)
                    .object(id.toString())
                    .build());
            return true;
        }

        @Override
        public void updateFile(UUID key, InputStream stream, Map<String, String> metadata) throws Exception {
            uploadFile(key, stream, metadata);
        }

        @Override
        public boolean fileExists(UUID id) throws Exception {
            try {
                client.statObject(StatObjectArgs.builder()
                        .bucket(bucket)
                        .object(id.toString())
                        .build());
                // If object status information can be successfully retrieved, the file exists
                return true;
            } catch (io.minio.errors.ErrorResponseException e) {
                // When the file doesn't exist, MinIO throws an ErrorResponseException
                if (e.errorResponse().code().equals("NoSuchKey")) {
                    return false;
                }
                // For other errors, continue to throw the exception
                throw e;
            }
        }

        // Get FileType enum based on MIME type
        private FileType getFileTypeFromMimeType(String mimeType) {
            for (FileType type : FileType.values()) {
                if (type.getMimeType().equals(mimeType)) {
                    return type;
                }
            }
            // todo: Default to TXT type or consider adding an UNKNOWN type
            return FileType.TXT;
        }
    }