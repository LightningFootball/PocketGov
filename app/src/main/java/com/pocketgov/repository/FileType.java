package com.pocketgov.repository;

/**
 * FileType enumeration class
 * <p>
 * This class defines various file types and their corresponding MIME types.
 * Used for file type identification and MIME type resolution in the application.
 *
 * @author Zerun Li @u8014096
 */
public enum FileType {
    // document types
    PDF("application/pdf"),
    DOCX("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
    DOC("application/msword"),
    XLSX("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    XLS("application/vnd.ms-excel"),
    PPTX("application/vnd.openxmlformats-officedocument.presentationml.presentation"),
    PPT("application/vnd.ms-powerpoint"),
    TXT("text/plain"),
    JSON("application/json"),
    XML("application/xml"),

    // image types
    JPEG("image/jpeg"),
    JPG("image/jpeg"),
    PNG("image/png"),
    GIF("image/gif"),
    BMP("image/bmp"),
    TIFF("image/tiff"),
    SVG("image/svg+xml"),
    WEBP("image/webp"),
    ICO("image/x-icon"),

    // video types
    MP4("video/mp4"),
    AVI("video/x-msvideo"),
    MOV("video/quicktime"),
    WMV("video/x-ms-wmv"),
    MPEG("video/mpeg"),
    FLV("video/x-flv"),
    WEBM("video/webm"),
    MKV("video/x-matroska");


    private final String fileType;

    /**
     * Constructor for FileType enum
     *
     * @param fileType The MIME type string for this file type
     */
    FileType(String fileType) {
        this.fileType = fileType;
    }

    /**
     * Get the MIME type string for this file type
     *
     * @return String representation of the MIME type
     */
    public String getFileType() {
        return fileType;
    }
}