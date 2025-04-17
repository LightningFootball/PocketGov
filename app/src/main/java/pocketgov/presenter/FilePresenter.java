package pocketgov.presenter;

    import pocketgov.data.FileRepository;
    import pocketgov.data.MinioFileRepository;
    import pocketgov.model.FileInfo;
    import pocketgov.model.FileType;
    import pocketgov.util.FileLockManager;
    import pocketgov.util.JsonUtil;
    import pocketgov.util.XmlUtil;

    import java.io.InputStream;
    import java.util.List;
    import java.util.Map;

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
        public void upload(String key, InputStream stream, Map<String, String> metadata) {
            try {
                FileInfo info = repo.uploadFile(key, stream, metadata);
                view.onUploadSuccess(info);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void download(String key) {
            try {
                FileInfo info = repo.getFileInfo(key);
                InputStream s = repo.downloadFile(key);
                view.onDownloadReady(s, info);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void delete(String key) {
            try {
                repo.deleteFile(key);
                view.onDeleteSuccess(key);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void update(String key, InputStream stream, Map<String, String> metadata) {
            try {
                FileInfo info = repo.updateFile(key, stream, metadata);
                view.onUploadSuccess(info);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void list(String prefix) {
            try {
                List<FileInfo> list = repo.listFiles(prefix);
                view.onListFiles(list);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void getInfo(String key) {
            try {
                FileInfo info = repo.getFileInfo(key);
                view.onUploadSuccess(info);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void parseStructured(String key, FileType fileType) {
            try {
                InputStream s = repo.downloadFile(key);
                Object data;

                if (fileType == FileType.JSON) {
                    data = JsonUtil.fromJson(s);
                } else if (fileType == FileType.XML) {
                    data = XmlUtil.fromXml(s);
                } else {
                    throw new IllegalArgumentException("Only JSON and XML formats are supported for structured parsing");
                }

                view.onParseSuccess(key, data, fileType);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void saveStructured(String key, Object data, FileType fileType) {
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

                FileInfo info = repo.uploadFile(key, stream, meta);
                view.onUploadSuccess(info);
            } catch (Exception e) {
                view.onError(e);
            }
        }

        @Override
        public void lock(String key) {
            FileLockManager.lock(key);
        }

        @Override
        public void unlock(String key) {
            FileLockManager.unlock(key);
        }
    }