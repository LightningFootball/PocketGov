package pocketgov.model;

import java.time.ZonedDateTime;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

/**
 * This class represents a form data entity in the system.
 *
 * @author Zerun Li
 */
public class FormData {
    private String id;
    private String name;
    private String formType;
    private String content;
    private ZonedDateTime createdTime;
    private ZonedDateTime lastModifiedTime;

    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();
    private static final XmlMapper XML_MAPPER = new XmlMapper();
}