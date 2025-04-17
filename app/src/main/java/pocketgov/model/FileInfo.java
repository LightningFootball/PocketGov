package pocketgov.model;

import java.net.URI;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * File info metadata class
 * <p>
 * name, size, type, path, createdTime, version are required and immutable after creation
 * modifiedTime is optional and can be updated
 *
 * @author Zerun Li
 */
public class FileInfo {
    // Unique identifier for the file
    private final UUID id;
    // File actual name
// todo: confirm if the file name includes extension, and then clarify here
    private final String name;
    // File size in bytes
    private final long size;
    private final FileType type;
    // Uniform Resource Identifier in object storage
    private final java.net.URI path;
    private final Instant createdTime;
    private final int version;

    // Optional field
    private Instant modifiedTime;

    private FileInfo(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.size = builder.size;
        this.type = builder.type;
        this.path = builder.path;
        this.createdTime = builder.createdTime;
        this.version = builder.version;

        this.modifiedTime=builder.modifiedTime;
    }

    // Getter methods
    public String getName() {
        return name;
    }

    public long getSize() {
        return size;
    }

    public FileType getType() {
        return type;
    }

    public URI getPath() {
        return path;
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

    // Setter methods
    public void setModifiedTime(Instant modifiedTime) {
        this.modifiedTime = modifiedTime;
    }

    public static Builder builder(UUID id,
                                  String name,
                                  long size,
                                  FileType type,
                                  URI path,
                                  Instant createdTime,
                                  int version) {
        return new Builder(id, name, size, type, path, createdTime, version);
    }

    // Internal static builder class
    public static class Builder {
        private final UUID id;
        private final String name;
        private final long size;
        private final FileType type;
        private final URI path;
        private final Instant createdTime;
        private final int version;

        // Optional field
        private Instant modifiedTime=null;

        public Builder(UUID id,
                       String name,
                       long size,
                       FileType type,
                       URI path,
                       Instant createdTime,
                       int version) {
            if (id == null ||
                    name==null ||
                    size <= 0 ||
                    type == null ||
                    path == null ||
                    createdTime == null ||
                    version <= 0) {
                throw new IllegalArgumentException("Required fields must not be null");
            }
            this.id = id;
            this.name = name;
            this.size = size;
            this.type = type;
            this.path = path;
            this.createdTime = createdTime;
            this.version = version;
        }

        public Builder withModifiedTime(Instant modifiedTime) {
            this.modifiedTime = modifiedTime;
            return this;
        }

        public FileInfo build() {
            return new FileInfo(this);
        }
    }
}