package pocketgov.presenter;

import pocketgov.model.FileInfo;
import pocketgov.model.FileType;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * FileContract defines the contract between the View and Presenter for file operations.
 *
 * @author Zerun Li
 */
public interface FileContract {
    interface View {
        void onUploadSuccess(FileInfo info);
        void onDownloadReady(InputStream stream, FileInfo info);
        void onDeleteSuccess(String key);
        void onError(Throwable t);
        void onListFiles(List<FileInfo> files);
        void onParseSuccess(String key, Object data, FileType fileType);
    }

    interface Presenter {
        void attachView(View view);
        void detachView();

        void upload(String key, InputStream stream, Map<String,String> metadata);
        void download(String key);
        void delete(String key);
        void update(String key, InputStream stream, Map<String,String> metadata);
        void list(String prefix);
        void getInfo(String key);

        void parseStructured(String key, FileType fileType);
        void saveStructured(String key, Object data, FileType fileType);

        void lock(String key);
        void unlock(String key);
    }
}