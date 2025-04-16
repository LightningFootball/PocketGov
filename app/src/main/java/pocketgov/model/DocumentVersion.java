package pocketgov.model;

import java.time.ZonedDateTime;

/**
 * This class represents a document version entity in the system.
 *
 * @author Zerun Li
 */
public class DocumentVersion {
    private String id;
    private int version;
    private String path;
    private ZonedDateTime createdTime;
}
