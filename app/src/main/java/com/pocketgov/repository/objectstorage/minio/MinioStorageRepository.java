package com.pocketgov.repository.objectstorage.minio;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;

import io.minio.*;
import io.minio.errors.ErrorResponseException;

import java.io.InputStream;
import java.time.Instant;
import java.util.*;

/**
 * 基于MinIO的对象存储仓库实现
 *
 * @author Zerun Li @u8014096
 */
public class MinioStorageRepository implements ObjectStorageRepository {
    private final MinioClient client;
    private final String bucket;

    /**
     * 无需手动传参，自动从配置加载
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
            long partSize = 5 * 1024 * 1024; // 5MB
            Map<String, String> userMetadata = new HashMap<>();
            
            // 所有元数据键名统一使用小写（MinIO将键名标准化为小写）
            userMetadata.put("filename", fileInfo.getName());
            userMetadata.put("createdtime", fileInfo.getCreatedTime().toString());
            userMetadata.put("version", String.valueOf(fileInfo.getVersion()));
            
            // 添加用户自定义元数据（全部转为小写）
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
            throw new ObjectStorageException("MinIO服务器返回错误响应: " + e.errorResponse().message(), e);
        } catch (io.minio.errors.InsufficientDataException e) {
            throw new ObjectStorageException("从MinIO服务器读取的数据不足，可能是网络中断", e);
        } catch (io.minio.errors.InternalException e) {
            throw new ObjectStorageException("MinIO客户端内部错误: " + e.getMessage(), e);
        } catch (io.minio.errors.InvalidResponseException e) {
            throw new ObjectStorageException("MinIO服务器返回非预期响应: " + e.getMessage(), e);
        } catch (io.minio.errors.ServerException e) {
            throw new ObjectStorageException("MinIO服务器错误: " + e.getMessage(), e);
        } catch (io.minio.errors.XmlParserException e) {
            throw new ObjectStorageException("解析MinIO XML响应失败: " + e.getMessage(), e);
        } catch (java.io.IOException e) {
            throw new ObjectStorageException("读写文件流时发生IO异常: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new ObjectStorageException("保存文件到MinIO失败: " + e.getMessage(), e);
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
                throw new ObjectStorageException("文件不存在，ID: " + fileId, e);
            } else if (e.errorResponse().code().equals("NoSuchBucket")) {
                throw new ObjectStorageException("存储桶不存在: " + bucket, e);
            } else {
                throw new ObjectStorageException("MinIO服务器错误: " + e.errorResponse().message(), e);
            }
        } catch (io.minio.errors.InsufficientDataException e) {
            throw new ObjectStorageException("从MinIO服务器读取的数据不足，可能是网络中断", e);
        } catch (io.minio.errors.InternalException e) {
            throw new ObjectStorageException("MinIO客户端内部错误: " + e.getMessage(), e);
        } catch (io.minio.errors.InvalidResponseException e) {
            throw new ObjectStorageException("MinIO服务器返回非预期响应: " + e.getMessage(), e);
        } catch (io.minio.errors.ServerException e) {
            throw new ObjectStorageException("MinIO服务器错误: " + e.getMessage(), e);
        } catch (io.minio.errors.XmlParserException e) {
            throw new ObjectStorageException("解析MinIO XML响应失败: " + e.getMessage(), e);
        } catch (java.io.IOException e) {
            throw new ObjectStorageException("读取文件流时发生IO异常: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new ObjectStorageException("从MinIO加载文件失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<ObjectFileInfo> getFileInfo(UUID fileId) throws ObjectStorageException {
        try {
            StatObjectResponse stat = client.statObject(StatObjectArgs.builder()
                    .bucket(bucket)
                    .object(fileId.toString())
                    .build());

            // 从对象状态信息中提取元数据（MinIO返回的键名已经是小写的）
            Map<String, String> metadata = new HashMap<>(stat.userMetadata());
            
            // 获取基本元数据（使用全小写键名）
            String fileName = metadata.getOrDefault("filename", fileId.toString());
            
            // 获取创建时间
            Instant createdTime = null;
            String createdTimeStr = metadata.get("createdtime");
            if (createdTimeStr != null) {
                try {
                    createdTime = Instant.parse(createdTimeStr);
                } catch (Exception e) {
                    System.err.println("解析创建时间失败: " + createdTimeStr + ", 错误: " + e.getMessage());
                }
            }
            
            // 如果没有创建时间，使用当前时间作为默认值
            if (createdTime == null) {
                createdTime = Instant.now();
                System.out.println("使用当前时间作为创建时间的默认值");
            }
            
            // 获取版本
            int version = 1; // 默认版本为1
            String versionStr = metadata.get("version");
            if (versionStr != null) {
                try {
                    version = Integer.parseInt(versionStr);
                } catch (NumberFormatException e) {
                    System.err.println("解析版本号失败: " + versionStr + ", 使用默认值1");
                }
            }
            
            // 文件类型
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
            throw new ObjectStorageException("获取MinIO文件信息失败", e);
        } catch (Exception e) {
            throw new ObjectStorageException("获取MinIO文件信息失败", e);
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
            throw new ObjectStorageException("从MinIO删除文件失败", e);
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
            throw new ObjectStorageException("检查MinIO文件是否存在失败", e);
        } catch (Exception e) {
            throw new ObjectStorageException("检查MinIO文件是否存在失败", e);
        }
    }

    @Override
    public ObjectFileInfo updateFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException {
        ObjectFileInfo existingFileInfo = getFileInfo(fileInfo.getUuid()).orElseThrow(() -> new ObjectStorageException("文件不存在，无法更新"));
        saveFile(fileInfo,content);
        updateMetadata(fileInfo.getUuid(), fileInfo.getMetadata());
        return existingFileInfo;
    }

    @Override
    public ObjectFileInfo updateMetadata(UUID fileId, Map<String, String> metadata) throws ObjectStorageException {
        try {
            // 获取现有文件信息
            Optional<ObjectFileInfo> existingFileOpt = getFileInfo(fileId);
            if (!existingFileOpt.isPresent()) {
                throw new ObjectStorageException("文件不存在，无法更新元数据");
            }

            ObjectFileInfo existingFile = existingFileOpt.get();

            // MinIO不支持直接更新元数据，需要重新复制对象
            // 从原对象中下载内容
            try (InputStream content = loadFile(fileId)) {
                // 创建带有新元数据的文件信息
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

                // 保存更新的对象
                return saveFile(updatedFileInfo, content);
            }
        } catch (ObjectStorageException e) {
            throw e;
        } catch (Exception e) {
            throw new ObjectStorageException("更新MinIO文件元数据失败", e);
        }
    }

    // 根据MIME类型获取FileType枚举
    private FileType getFileTypeFromMimeType(String mimeType) {
        for (FileType type : FileType.values()) {
            if (type.getFileType().equals(mimeType)) {
                return type;
            }
        }
        // 默认为TXT类型
        return FileType.TXT;
    }
}