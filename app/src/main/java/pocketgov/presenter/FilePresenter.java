package pocketgov.presenter;

    import pocketgov.data.FileRepository;
    import pocketgov.data.MinioFileRepository;
    import pocketgov.model.FileInfo;
    import pocketgov.model.FileType;
    import pocketgov.util.FileLockManager;
    import pocketgov.util.JsonUtil;
    import pocketgov.util.XmlUtil;

    import java.io.InputStream;
    import java.time.Instant;
    import java.util.List;
    import java.util.Map;
    import java.util.UUID;

/**
     * Implementation of file operations
     *
     * @author Zerun Li
     */
    public class FilePresenter implements FileContract.Presenter {
        private FileContract.View view;
        private final FileRepository repo;

        public FilePresenter(FileRepository repo) {
            this.repo = repo;
        }

        @Override
        public void attachView(FileContract.View view) {
            this.view = view;
        }

        @Override
        public void detachView() {
            this.view = null;
        }

        @Override
        public void upload(UUID id, InputStream stream, Map<String, String> metadata) {
            try {
                repo.uploadFile(id, stream, metadata);
                view.onUploadSuccess(Instant.now());
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void download(UUID id) {
            try {
                InputStream s = repo.downloadFile(id);
                view.onDownloadReady(s, id);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void delete(UUID id) {
            try {
                repo.deleteFile(id);
                view.onDeleteSuccess(id);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void update(UUID id, InputStream stream, Map<String, String> metadata) {
            try {
                repo.updateFile(id, stream, metadata);
                view.onUploadSuccess(Instant.now());
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void parseStructured(UUID id, FileType fileType) {
            try {
                InputStream s = repo.downloadFile(id);
                Object data;

                if (fileType == FileType.JSON) {
                    data = JsonUtil.fromJson(s);
                } else if (fileType == FileType.XML) {
                    data = XmlUtil.fromXml(s);
                } else {
                    throw new IllegalArgumentException("Only JSON and XML formats are supported for structured parsing");
                }

                view.onParseSuccess(id, data, fileType);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void saveStructured(UUID id, Object data, FileType fileType) {
            try {
                InputStream stream;
                Map<String, String> meta;

                if (fileType == FileType.JSON) {
                    stream = JsonUtil.toJsonStream(data);
                    meta = Map.of("type", "application/json");
                } else if (fileType == FileType.XML) {
                    if (data instanceof org.w3c.dom.Document) {
                        stream = XmlUtil.toXmlStream((org.w3c.dom.Document) data);
                        meta = Map.of("type", "application/xml");
                    } else {
                        throw new IllegalArgumentException("XML data must be of type org.w3c.dom.Document");
                    }
                } else {
                    throw new IllegalArgumentException("Only JSON and XML formats are supported for structured saving");
                }

                repo.uploadFile(id, stream, meta);
                view.onUploadSuccess(Instant.now());
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void lock(UUID id) {
            FileLockManager.lock(id);
        }

        @Override
        public void unlock(UUID id) {
            FileLockManager.unlock(id);
        }
    }