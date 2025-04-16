package pocketgov.model;

public enum UploadStatus {
    SUCCESS("success"),
    FAILURE("failure"),
    IN_PROGRESS("in_progress"),
    PENDING("pending");

    private final String status;

    UploadStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
