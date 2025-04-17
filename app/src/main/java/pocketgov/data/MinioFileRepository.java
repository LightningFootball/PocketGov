package pocketgov.data;

    import pocketgov.model.FileType;

    import pocketgov.config.MinioConfig;
    import pocketgov.model.FileInfo;
    import io.minio.MinioClient;
    import io.minio.PutObjectArgs;
    import io.minio.GetObjectArgs;
    import io.minio.RemoveObjectArgs;
    import io.minio.StatObjectArgs;
    import io.minio.ListObjectsArgs;
    import io.minio.messages.Item;
    import io.minio.StatObjectResponse;

    import java.time.ZonedDateTime;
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
        public FileInfo uploadFile(String key, InputStream stream, Map<String, String> metadata) throws Exception {
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .stream(stream, -1, 1024 * 1024)
                    .headers(metadata)
                    .build());
            return getFileInfo(key);
        }

        @Override
        public InputStream downloadFile(String key) throws Exception {
            return client.getObject(GetObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .build());
        }

        @Override
        public boolean deleteFile(String key) throws Exception {
            client.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .build());
            return true;
        }

        @Override
        public FileInfo updateFile(String key, InputStream stream, Map<String, String> metadata) throws Exception {
            return uploadFile(key, stream, metadata);
        }

        @Override
        public List<FileInfo> listFiles(String prefix) throws Exception {
            List<FileInfo> list = new ArrayList<>();
            Iterable<io.minio.Result<Item>> results = client.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucket)
                            .prefix(prefix)
                            .build());

            for (io.minio.Result<Item> result : results) {
                Item item = result.get();
                list.add(getFileInfo(item.objectName()));
            }
            return list;
        }

        @Override
        public FileInfo getFileInfo(String key) throws Exception {
            StatObjectResponse stat = client.statObject(StatObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .build());
            FileInfo info = new FileInfo();
            info.setName(key);
            info.setSize(stat.size());
            info.setType(getFileTypeFromMimeType(stat.contentType()));
            info.setPath(bucket + "/" + key);

            ZonedDateTime lastModified = stat.lastModified();
            info.setCreatedTime(lastModified); // Using last modified time as creation time
            info.setModifiedTime(lastModified);

            String v = stat.userMetadata().getOrDefault("version", "1");
            info.setVersion(Integer.parseInt(v));
            return info;
        }

        @Override
        public boolean fileExists(String key) throws Exception {
            try {
                client.statObject(StatObjectArgs.builder()
                        .bucket(bucket)
                        .object(key)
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
            // Default to TXT type or consider adding an UNKNOWN type
            return FileType.TXT;
        }
    }