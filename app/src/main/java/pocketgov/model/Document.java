package pocketgov.model;

import java.time.ZonedDateTime;

/**
 * This class represents a document entity in the system.
 *
 * @author Zerun Li
 */
public class Document {
    private String id;
    private String title;
    private String uploader;
    private String path;
    private String description;
    private ZonedDateTime createdTime;
    private ZonedDateTime lastModifiedTime;
    private DocumentType type;


}
