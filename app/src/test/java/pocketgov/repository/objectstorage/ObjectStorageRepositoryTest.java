package pocketgov.repository.objectstorage;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import pocketgov.repository.mockClasses.MockObjectStorageRepository;

import static org.junit.Assert.*;

/**
 * Unit tests for implementations of the {@link ObjectStorageRepository} interface.
 * It uses a mock implementation {@link MockObjectStorageRepository} for testing.
 *
 * @author Zerun Li
 */
public class ObjectStorageRepositoryTest {

    private ObjectStorageRepository objectStorage;
    private UUID testFileId;
    private ObjectFileInfo testFileInfo;
    private String testContent;

    @Before
    public void setUp() {
        objectStorage = new MockObjectStorageRepository();
        testFileId = UUID.randomUUID();
        testContent = "This is test content";
        
        // Prepare test file info
        Map<String, String> metadata = new HashMap<>();
        metadata.put("owner", "testUser");
        metadata.put("description", "Test file");
        
        testFileInfo = ObjectFileInfo.builder(
            testFileId,
            "test.txt",
            testContent.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            Instant.now(),
            1
        )
        .withMetadata(metadata)
        .build();
    }

    /**
     * Tests saving and loading a file.
     * @throws ObjectStorageException if an error occurs during storage operations.
     */
    @Test
    public void testSaveAndLoadFile() throws ObjectStorageException {
        // Save the file
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        ObjectFileInfo savedFileInfo = objectStorage.saveFile(testFileInfo, contentStream);
        
        // Verify save result
        assertNotNull("Saved file info should not be null", savedFileInfo);
        assertEquals("File ID should match", testFileId, savedFileInfo.getUuid());
        
        // Load the file
        InputStream loadedContentStream = objectStorage.loadFile(testFileId);
        assertNotNull("Loaded file content should not be null", loadedContentStream);
        
        // Read loaded content
        try {
            byte[] buffer = new byte[1024];
            int bytesRead = loadedContentStream.read(buffer);
            String loadedContent = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
            assertEquals("Loaded content should match original content", testContent, loadedContent);
        } catch (Exception e) {
            fail("Error reading file content: " + e.getMessage());
        }
    }

    /**
     * Tests retrieving file information.
     * @throws ObjectStorageException if an error occurs during storage operations.
     */
    @Test
    public void testGetFileInfo() throws ObjectStorageException {
        // Save the file
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // Get file info
        Optional<ObjectFileInfo> fileInfoOpt = objectStorage.getFileInfo(testFileId);
        assertTrue("File info should be found", fileInfoOpt.isPresent());
        
        ObjectFileInfo retrievedFileInfo = fileInfoOpt.get();
        assertEquals("File name should match", "test.txt", retrievedFileInfo.getName());
        assertEquals("File type should match", FileType.TXT, retrievedFileInfo.getFileType());
        assertEquals("File size should match", testContent.getBytes(StandardCharsets.UTF_8).length, retrievedFileInfo.getSize());
        
        // Check metadata
        Map<String, String> metadata = retrievedFileInfo.getMetadata();
        assertEquals("Metadata item count should be 2", 2, metadata.size());
        assertEquals("Owner metadata should match", "testUser", metadata.get("owner"));
        assertEquals("Description metadata should match", "Test file", metadata.get("description"));
    }

    /**
     * Tests updating a file's content and metadata.
     * @throws ObjectStorageException if an error occurs during storage operations.
     */
    @Test
    public void testUpdateFile() throws ObjectStorageException {
        // Save the initial file
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // Prepare updated content
        String updatedContent = "This is updated content";
        InputStream updatedContentStream = new ByteArrayInputStream(updatedContent.getBytes(StandardCharsets.UTF_8));
        
        // Create updated file info
        ObjectFileInfo updatedFileInfo = ObjectFileInfo.builder(
            testFileId,
            "test.txt",
            updatedContent.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            testFileInfo.getCreatedTime(),
            2 // Incremented version
        )
        .withModifiedTime(Instant.now())
        .withMetadata(testFileInfo.getMetadata())
        .build();
        
        // Update the file
        ObjectFileInfo result = objectStorage.updateFile(updatedFileInfo, updatedContentStream);
        assertNotNull("Update result should not be null", result);
        assertEquals("Version should be updated", 2, result.getVersion());
        
        // Verify updated content
        InputStream loadedContentStream = objectStorage.loadFile(testFileId);
        try {
            byte[] buffer = new byte[1024];
            int bytesRead = loadedContentStream.read(buffer);
            String loadedContent = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
            assertEquals("Updated content should match", updatedContent, loadedContent);
        } catch (Exception e) {
            fail("Error reading updated file content: " + e.getMessage());
        }
    }

    /**
     * Tests updating only the metadata of a file.
     * @throws ObjectStorageException if an error occurs during storage operations.
     */
    @Test
    public void testUpdateMetadata() throws ObjectStorageException {
        // Save the initial file
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // Prepare new metadata
        Map<String, String> newMetadata = new HashMap<>();
        newMetadata.put("status", "updated");
        newMetadata.put("owner", "newUser"); // Overwrite existing key
        
        // Update metadata
        ObjectFileInfo updatedInfo = objectStorage.updateMetadata(testFileId, newMetadata);
        assertNotNull("Updated file info should not be null", updatedInfo);
        
        // Verify metadata update
        Map<String, String> updatedMetadata = updatedInfo.getMetadata();
        assertEquals("Metadata item count should be 3", 3, updatedMetadata.size()); // description, owner, status
        assertEquals("Owner metadata should be updated", "newUser", updatedMetadata.get("owner"));
        assertEquals("Status metadata should be added", "updated", updatedMetadata.get("status"));
        assertEquals("Description metadata should be preserved", "Test file", updatedMetadata.get("description"));
    }

    /**
     * Tests deleting a file.
     * @throws ObjectStorageException if an error occurs during storage operations.
     */
    @Test
    public void testDeleteFile() throws ObjectStorageException {
        // Save the file first
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // Verify file exists
        assertTrue("File should exist before deletion", objectStorage.fileExists(testFileId));
        
        // Delete the file
        boolean deleted = objectStorage.deleteFile(testFileId);
        assertTrue("Deletion should be successful", deleted);
        
        // Verify file no longer exists
        assertFalse("File should not exist after deletion", objectStorage.fileExists(testFileId));
        
        // Try to get info of deleted file
        Optional<ObjectFileInfo> fileInfoOpt = objectStorage.getFileInfo(testFileId);
        assertFalse("Should not find info for a deleted file", fileInfoOpt.isPresent());
    }

    /**
     * Tests that loading a non-existent file throws an ObjectStorageException.
     * @throws ObjectStorageException Expected exception.
     */
    @Test(expected = ObjectStorageException.class)
    public void testLoadNonExistentFile() throws ObjectStorageException {
        // Attempting to load a non-existent file should throw an exception
        objectStorage.loadFile(UUID.randomUUID());
    }

    /**
     * Tests the fileExists method.
     * @throws ObjectStorageException if an error occurs during storage operations.
     */
    @Test
    public void testFileExists() throws ObjectStorageException {
        // Check before saving
        assertFalse("File should not exist initially", objectStorage.fileExists(testFileId));
        
        // Save the file
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // Check after saving
        assertTrue("File should exist after saving", objectStorage.fileExists(testFileId));
    }

    /**
     * Tests that updating a non-existent file throws an ObjectStorageException.
     * @throws ObjectStorageException Expected exception.
     */
    @Test(expected = ObjectStorageException.class)
    public void testUpdateNonExistentFile() throws ObjectStorageException {
        // Attempting to update a non-existent file should throw an exception
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        // Using testFileInfo which has a specific UUID; this file hasn't been saved in this test context.
        objectStorage.updateFile(testFileInfo, contentStream); 
    }

    /**
     * Tests that updating metadata for a non-existent file throws an ObjectStorageException.
     * @throws ObjectStorageException Expected exception.
     */
    @Test(expected = ObjectStorageException.class)
    public void testUpdateMetadataForNonExistentFile() throws ObjectStorageException {
        // Attempting to update metadata for a non-existent file should throw an exception
        Map<String, String> metadata = new HashMap<>();
        metadata.put("test", "value");
        objectStorage.updateMetadata(UUID.randomUUID(), metadata);
    }
} 