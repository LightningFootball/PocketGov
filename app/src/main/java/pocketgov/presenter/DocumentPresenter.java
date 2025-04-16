package pocketgov.presenter;

import java.io.File;

public interface DocumentPresenter {
    /**
     * Uploads a document to the server.
     *
     * @param file The file to be uploaded.
     */
    void uploadDocument(File file);

    /**
     * Downloads a document from the server.
     *
     * @param documentId The ID of the document to be downloaded.
     */
    void downloadDocument(String documentId);

    /**
     * Deletes a document from the server.
     *
     * @param documentId The ID of the document to be deleted.
     */
    void deleteDocument(String documentId);
}
