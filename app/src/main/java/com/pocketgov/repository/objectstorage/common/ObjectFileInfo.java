package com.pocketgov.repository.objectstorage.common;

import com.pocketgov.repository.FileType;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Document version is not in used. Because UI part is not implemented document related features.
 */

/**
 * Object storage file information model
 * <p>
 * id, name, size, type, createdTime, version are required and immutable fields after creation
 * modifiedTime is an optional field and can be updated
 * metadata is used to store additional file metadata
 *
 * @author Zerun Li @u8014096
 */
public class ObjectFileInfo {
    // Unique identifier for the file
    private final UUID id;
    // File name (including extension)
    private final String name;
    // File size (in bytes)
    private final long size;
    // File type
    private final FileType type;
    // Creation time
    private final Instant createdTime;
    // File version
    private final int version;
    // Additional metadata
    private final Map<String, String> metadata;
    // File modification time (optional)
    private Instant modifiedTime;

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

    public static Builder builder(UUID id,
                                  String name,
                                  long size,
                                  FileType type,
                                  Instant createdTime,
                                  int version) {
        return new Builder(id, name, size, type, createdTime, version);
    }

    // Getter methods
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

    // Setter methods (only for mutable fields)
    public void setModifiedTime(Instant modifiedTime) {
        this.modifiedTime = modifiedTime;
    }

    public int getVersion() {
        return version;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    // Internal static builder class
    public static class Builder {
        private final UUID id;
        private final String name;
        private final long size;
        private final FileType type;
        private final Instant createdTime;
        private final int version;

        // Optional fields
        private Instant modifiedTime = null;
        private final Map<String, String> metadata = new HashMap<>();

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
                throw new IllegalArgumentException("Required fields cannot be null");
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