package pocketgov.model;

    import java.time.ZonedDateTime;

    /**
     * File info metadata class
     *
     * @author Zerun Li
     */
    public class FileInfo {
        private String name;
        private long size;
        private FileType type;
        private String path;
        private ZonedDateTime createdTime;
        private ZonedDateTime modifiedTime;
        private int version;

        public FileInfo() {}

        public FileInfo(String name, long size, FileType type, String path,
                        ZonedDateTime createdTime, ZonedDateTime modifiedTime, int version) {
            this.name = name;
            this.size = size;
            this.type = type;
            this.path = path;
            this.createdTime = createdTime;
            this.modifiedTime = modifiedTime;
            this.version = version;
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

        public String getPath() {
            return path;
        }

        public ZonedDateTime getCreatedTime() {
            return createdTime;
        }

        public ZonedDateTime getModifiedTime() {
            return modifiedTime;
        }

        public int getVersion() {
            return version;
        }

        // Setter methods
        public void setName(String name) {
            this.name = name;
        }

        public void setSize(long size) {
            this.size = size;
        }

        public void setType(FileType type) {
            this.type = type;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public void setCreatedTime(ZonedDateTime createdTime) {
            this.createdTime = createdTime;
        }

        public void setModifiedTime(ZonedDateTime modifiedTime) {
            this.modifiedTime = modifiedTime;
        }

        public void setVersion(int version) {
            this.version = version;
        }
    }