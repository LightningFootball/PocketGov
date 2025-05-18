package pocketgov.repository.util;

import com.pocketgov.repository.FileType;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for utility methods related to the {@link FileType} enum.
 * <p>
 * Note: The helper methods being tested (e.g., {@code getFileTypeFromExtension})
 * are currently defined within this test class itself. Ideally, these should be part of
 * the {@link FileType} enum or a separate utility class in the main source code.
 *
 * @author Zerun Li
 */
public class FileTypeUtilTest {

    /**
     * Tests retrieving {@link FileType} based on file extension.
     */
    @Test
    public void testGetFileTypeFromExtension() {
        // Test common file extensions
        assertEquals(FileType.PDF, getFileTypeFromExtension("pdf"));
        assertEquals(FileType.DOCX, getFileTypeFromExtension("docx"));
        assertEquals(FileType.JPG, getFileTypeFromExtension("jpg"));
        assertEquals(FileType.PNG, getFileTypeFromExtension("png"));
        assertEquals(FileType.MP4, getFileTypeFromExtension("mp4"));
        
        // Test uppercase extensions
        assertEquals(FileType.PDF, getFileTypeFromExtension("PDF"));
        assertEquals(FileType.DOCX, getFileTypeFromExtension("DOCX"));
        
        // Test non-existent extensions, expect null
        assertNull(getFileTypeFromExtension("unknown"));
        assertNull(getFileTypeFromExtension(""));
        assertNull(getFileTypeFromExtension(null));
    }
    
    /**
     * Tests retrieving {@link FileType} based on MIME type.
     */
    @Test
    public void testGetFileTypeFromMimeType() {
        // Test common MIME types
        assertEquals(FileType.PDF, getFileTypeFromMimeType("application/pdf"));
        assertEquals(FileType.DOCX, getFileTypeFromMimeType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
        assertEquals(FileType.PNG, getFileTypeFromMimeType("image/png"));
        assertEquals(FileType.MP4, getFileTypeFromMimeType("video/mp4"));
        
        // Test non-existent MIME types, expect null
        assertNull(getFileTypeFromMimeType("application/unknown"));
        assertNull(getFileTypeFromMimeType(""));
        assertNull(getFileTypeFromMimeType(null));
    }
    
    /**
     * Tests retrieving {@link FileType} based on filename.
     */
    @Test
    public void testGetFileTypeFromFilename() {
        // Test common filenames
        assertEquals(FileType.PDF, getFileTypeFromFilename("document.pdf"));
        assertEquals(FileType.DOCX, getFileTypeFromFilename("document.docx"));
        assertEquals(FileType.JPG, getFileTypeFromFilename("image.jpg"));
        assertEquals(FileType.PNG, getFileTypeFromFilename("image.png"));
        assertEquals(FileType.MP4, getFileTypeFromFilename("video.mp4"));
        
        // Test filenames with multiple dots
        assertEquals(FileType.PDF, getFileTypeFromFilename("document.example.pdf"));
        assertEquals(FileType.DOCX, getFileTypeFromFilename("document.backup.docx"));
        
        // Test uppercase extensions in filenames
        assertEquals(FileType.PDF, getFileTypeFromFilename("document.PDF"));
        assertEquals(FileType.DOCX, getFileTypeFromFilename("document.DOCX"));
        
        // Test filenames without extensions, expect null
        assertNull(getFileTypeFromFilename("document"));
        assertNull(getFileTypeFromFilename("document."));
        assertNull(getFileTypeFromFilename(""));
        assertNull(getFileTypeFromFilename(null));
    }
    
    // Helper methods simulating utility functions that might exist in FileType or a FileTypeUtil class.
    // These are part of the test setup here to demonstrate the test logic.
    
    /**
     * Retrieves {@link FileType} from a file extension string.
     * This is a helper method for testing purposes.
     * @param extension The file extension (e.g., "pdf", "docx").
     * @return The corresponding {@link FileType}, or null if not found or input is invalid.
     */
    private FileType getFileTypeFromExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return null;
        }
        
        String lowerExt = extension.toLowerCase();
        for (FileType type : FileType.values()) {
            if (type.name().equalsIgnoreCase(lowerExt)) {
                return type;
            }
        }
        
        return null;
    }
    
    /**
     * Retrieves {@link FileType} from a MIME type string.
     * This is a helper method for testing purposes.
     * @param mimeType The MIME type string (e.g., "application/pdf").
     * @return The corresponding {@link FileType}, or null if not found or input is invalid.
     */
    private FileType getFileTypeFromMimeType(String mimeType) {
        if (mimeType == null || mimeType.isEmpty()) {
            return null;
        }
        
        for (FileType type : FileType.values()) {
            if (type.getFileType().equals(mimeType)) {
                return type;
            }
        }
        
        return null;
    }
    
    /**
     * Retrieves {@link FileType} from a full filename.
     * This is a helper method for testing purposes.
     * @param filename The filename (e.g., "mydoc.pdf").
     * @return The corresponding {@link FileType}, or null if no extension is found or input is invalid.
     */
    private FileType getFileTypeFromFilename(String filename) {
        if (filename == null || filename.isEmpty() || !filename.contains(".")) {
            return null;
        }
        
        String extension = filename.substring(filename.lastIndexOf(".") + 1);
        return getFileTypeFromExtension(extension);
    }
} 