package pocketgov.presenter;

import pocketgov.model.FileInfo;
import pocketgov.model.FileType;

import java.io.InputStream;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * FileContract defines the contract between the View and Presenter for file operations.
 *
 * @author Zerun Li
 */
public interface FileContract {
    interface View {
        void onUploadSuccess(Instant creationTime);
        void onDownloadReady(InputStream stream, UUID id);
        void onDeleteSuccess(UUID id);
        void onError(Throwable t);
        void onParseSuccess(UUID id, Object data, FileType fileType);
    }

    interface Presenter {
        void attachView(View view);
        void detachView();

        void upload(UUID id, InputStream stream, Map<String,String> metadata);
        void download(UUID id);
        void delete(UUID id);
        void update(UUID id, InputStream stream, Map<String,String> metadata);

        void parseStructured(UUID id, FileType fileType);
        void saveStructured(UUID id, Object data, FileType fileType);

        void lock(UUID id);
        void unlock(UUID id);
    }
}