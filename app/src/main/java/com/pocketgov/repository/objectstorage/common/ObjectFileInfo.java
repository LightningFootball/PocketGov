package com.pocketgov.repository.objectstorage.common;

import com.pocketgov.repository.FileType;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 对象存储文件信息模型
 * <p>
 * id, name, size, type, createdTime, version 是必填且创建后不可变的字段
 * modifiedTime 是可选字段且可以更新
 * metadata 用于存储额外的文件元数据
 *
 * @author Zerun Li @u8014096
 */
public class ObjectFileInfo {
    // 文件的唯一标识符
    private final UUID id;
    // 文件名（包括扩展名）
    private final String name;
    // 文件大小（字节）
    private final long size;
    // 文件类型
    private final FileType type;
    // 创建时间
    private final Instant createdTime;
    // 文件版本
    private final int version;
    // 文件修改时间（可选）
    private Instant modifiedTime;
    // 附加元数据
    private final Map<String, String> metadata;

    private ObjectFileInfo(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.size = builder.size;
        this.type = builder.type;
        this.createdTime = builder.createdTime;
        this.version = builder.version;
        this.modifiedTime = builder.modifiedTime;
        this.metadata = Collections.unmodifiableMap(new HashMap<>(builder.metadata));
    }

    // Getter 方法
    public UUID getUuid() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getSize() {
        return size;
    }

    public FileType getFileType() {
        return type;
    }

    public Instant getCreatedTime() {
        return createdTime;
    }

    public Instant getModifiedTime() {
        return modifiedTime;
    }

    public int getVersion() {
        return version;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    // Setter 方法（只有可变字段才有）
    public void setModifiedTime(Instant modifiedTime) {
        this.modifiedTime = modifiedTime;
    }

    public static Builder builder(UUID id,
                                  String name,
                                  long size,
                                  FileType type,
                                  Instant createdTime,
                                  int version) {
        return new Builder(id, name, size, type, createdTime, version);
    }

    // 内部静态构建器类
    public static class Builder {
        private final UUID id;
        private final String name;
        private final long size;
        private final FileType type;
        private final Instant createdTime;
        private final int version;

        // 可选字段
        private Instant modifiedTime = null;
        private Map<String, String> metadata = new HashMap<>();

        public Builder(UUID id,
                       String name,
                       long size,
                       FileType type,
                       Instant createdTime,
                       int version) {
            if (id == null ||
                    name == null ||
                    size <= 0 ||
                    type == null ||
                    createdTime == null ||
                    version <= 0) {
                throw new IllegalArgumentException("必填字段不能为空");
            }
            this.id = id;
            this.name = name;
            this.size = size;
            this.type = type;
            this.createdTime = createdTime;
            this.version = version;
        }

        public Builder withModifiedTime(Instant modifiedTime) {
            this.modifiedTime = modifiedTime;
            return this;
        }

        public Builder withMetadata(Map<String, String> metadata) {
            if (metadata != null) {
                this.metadata.putAll(metadata);
            }
            return this;
        }

        public Builder addMetadata(String key, String value) {
            if (key != null && value != null) {
                this.metadata.put(key, value);
            }
            return this;
        }

        public ObjectFileInfo build() {
            return new ObjectFileInfo(this);
        }
    }
}