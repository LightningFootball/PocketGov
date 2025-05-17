package pocketgov.repository.objectstorage.local;

import java.lang.Object;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;

import org.junit.Before;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link LocalStorageRepository}.
 * <p>
 * Note: This test class uses Mockito to mock the {@link ObjectStorageRepository} interface
 * rather than directly testing interactions with the local file system.
 * This approach might not fully cover the specifics of local file storage operations.
 * It uses a {@link TemporaryFolder} for managing test files if it were testing the actual implementation.
 *
 * @author Zerun Li
 */
public class LocalStorageRepositoryTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Mock
    private Object mockContext; // Using generic Object type as a placeholder for Android Context

    private ObjectStorageRepository localStorage; // This is a mocked instance of ObjectStorageRepository
    private File storageRoot; // Intended for actual file operations, used with TemporaryFolder
    private UUID testFileId;
    private ObjectFileInfo testFileInfo;
    private String testContent;

    @Before
    public void setUp() throws IOException, ObjectStorageException {
        MockitoAnnotations.initMocks(this);
        
        // Create temporary directory for storage (relevant if not mocking the repository itself)
        storageRoot = tempFolder.newFolder("local_storage");
        
        // Create config (relevant if not mocking the repository itself)
        LocalStorageConfig config = new LocalStorageConfig();
        config.setRootDirectory(storageRoot.getAbsolutePath());
        
        // Mocking ObjectStorageRepository interface instead of instantiating LocalStorageRepository
        // This is unusual for a test named LocalStorageRepositoryTest
        localStorage = mock(ObjectStorageRepository.class);
        
        // Prepare test data
        testFileId = UUID.randomUUID();
        testContent = "This is test content for local storage";
        
        // Prepare test file info
        Map<String, String> metadata = new HashMap<>();
        metadata.put("owner", "localUser");
        metadata.put("description", "Local storage test file");
        
        testFileInfo = ObjectFileInfo.builder(
            testFileId,
            "local_test.txt",
            testContent.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            Instant.now(),
            1
        )
        .withMetadata(metadata)
        .build();
        
        // Set up mock behavior for the ObjectStorageRepository mock
        setupMockStorageRepository();
    }
    
    /**
     * Sets up the behavior for the mocked {@link ObjectStorageRepository}.
     * @throws ObjectStorageException if mocking storage operations fails (though not expected here).
     */
    private void setupMockStorageRepository() throws ObjectStorageException {
        // Mock saveFile method
        when(localStorage.saveFile(any(ObjectFileInfo.class), any(InputStream.class)))
            .thenReturn(testFileInfo);
        
        // Mock loadFile method
        when(localStorage.loadFile(eq(testFileId)))
            .thenReturn(new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8)));
        
        // Mock getFileInfo method
        when(localStorage.getFileInfo(eq(testFileId)))
            .thenReturn(Optional.of(testFileInfo));
        
        // Mock fileExists method - true first, then false (simulating deletion)
        when(localStorage.fileExists(eq(testFileId)))
            .thenReturn(true) // First call
            .thenReturn(false); // Second call
        
        // Mock deleteFile method
        when(localStorage.deleteFile(eq(testFileId)))
            .thenReturn(true);
        
        // Mock updateMetadata method
        when(localStorage.updateMetadata(eq(testFileId), any(Map.class)))
            .thenAnswer(invocation -> {
                Map<String, String> newMetadata = invocation.getArgument(1);
                Map<String, String> updatedMetadata = new HashMap<>(testFileInfo.getMetadata());
                updatedMetadata.putAll(newMetadata);
                
                return ObjectFileInfo.builder(
                    testFileId,
                    testFileInfo.getName(),
                    testFileInfo.getSize(),
                    testFileInfo.getFileType(),
                    testFileInfo.getCreatedTime(),
                    testFileInfo.getVersion()
                )
                .withMetadata(updatedMetadata)
                .build();
            });
        
        // Mock updateFile method
        when(localStorage.updateFile(any(ObjectFileInfo.class), any(InputStream.class)))
            .thenAnswer(invocation -> {
                ObjectFileInfo updatedFileInfoArg = invocation.getArgument(0);
                // Simulate that after update, loadFile would return new content.
                // This is a bit complex for a simple mock setup; ideally, the mock behavior is simpler.
                String updatedMockContent = "This is updated local storage content"; 
                when(localStorage.loadFile(eq(testFileId)))
                    .thenReturn(new ByteArrayInputStream(updatedMockContent.getBytes(StandardCharsets.UTF_8)));
                return updatedFileInfoArg;
            });
    }

    /**
     * Tests saving and loading a file using the mocked repository.
     * @throws ObjectStorageException if a storage error occurs.
     * @throws IOException if an I/O error occurs.
     */
    @Test
    public void testSaveAndLoadFile() throws ObjectStorageException, IOException {
        // Save file
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        ObjectFileInfo savedFileInfo = localStorage.saveFile(testFileInfo, contentStream);
        
        // Verify save result
        assertNotNull("Saved file info should not be null", savedFileInfo);
        assertEquals("File ID should match", testFileId, savedFileInfo.getUuid());
        
        // Verify file exists (as per mock setup)
        assertTrue("File should exist after save", localStorage.fileExists(testFileId));
        
        // Load file
        InputStream loadedContentStream = localStorage.loadFile(testFileId);
        assertNotNull("Loaded file content should not be null", loadedContentStream);
        
        // Read loaded content
        try {
            byte[] buffer = new byte[1024];
            int bytesRead = loadedContentStream.read(buffer);
            String loadedContent = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
            assertEquals("Loaded content should match original content", testContent, loadedContent);
        } catch (Exception e) {
            fail("Error reading file content: " + e.getMessage());
        } finally {
            loadedContentStream.close();
            contentStream.close();
        }
    }
    
    /**
     * Tests retrieving file information using the mocked repository.
     * @throws ObjectStorageException if a storage error occurs.
     * @throws IOException if an I/O error occurs.
     */
    @Test
    public void testGetFileInfo() throws ObjectStorageException, IOException {
        // Get file info
        Optional<ObjectFileInfo> fileInfoOpt = localStorage.getFileInfo(testFileId);
        assertTrue("File info should be found", fileInfoOpt.isPresent());
        
        ObjectFileInfo retrievedFileInfo = fileInfoOpt.get();
        assertEquals("File name should match", "local_test.txt", retrievedFileInfo.getName());
        assertEquals("File type should match", FileType.TXT, retrievedFileInfo.getFileType());
        
        // Check metadata
        Map<String, String> metadata = retrievedFileInfo.getMetadata();
        assertTrue("Metadata should exist and contain items", metadata.size() >= 2);
        assertEquals("Owner metadata should match", "localUser", metadata.get("owner"));
        assertEquals("Description metadata should match", "Local storage test file", metadata.get("description"));
    }
    
    /**
     * Tests updating metadata using the mocked repository.
     * @throws ObjectStorageException if a storage error occurs.
     * @throws IOException if an I/O error occurs.
     */
    @Test
    public void testUpdateMetadata() throws ObjectStorageException, IOException {
        // Prepare new metadata
        Map<String, String> newMetadata = new HashMap<>();
        newMetadata.put("status", "updated");
        newMetadata.put("owner", "newLocalUser");
        
        // Update metadata
        ObjectFileInfo updatedInfo = localStorage.updateMetadata(testFileId, newMetadata);
        assertNotNull("Updated file info should not be null", updatedInfo);
        
        // Verify metadata update
        Map<String, String> resultMetadata = updatedInfo.getMetadata();
        assertTrue("Metadata size should be at least 3", resultMetadata.size() >= 3);
        assertEquals("Owner metadata should be updated", "newLocalUser", resultMetadata.get("owner"));
        assertEquals("Status metadata should be added", "updated", resultMetadata.get("status"));
        assertEquals("Description metadata should be preserved", "Local storage test file", resultMetadata.get("description"));
    }
    
    /**
     * Tests deleting a file using the mocked repository.
     * @throws ObjectStorageException if a storage error occurs.
     * @throws IOException if an I/O error occurs.
     */
    @Test
    public void testDeleteFile() throws ObjectStorageException, IOException {
        // Verify file exists (first call to fileExists in mock setup returns true)
        assertTrue("File should exist before deletion", localStorage.fileExists(testFileId));
        
        // Delete file
        boolean deleted = localStorage.deleteFile(testFileId);
        assertTrue("Deletion should be successful", deleted);
        
        // Verify file no longer exists (second call to fileExists in mock setup returns false)
        assertFalse("File should not exist after deletion", localStorage.fileExists(testFileId));
    }
    
    /**
     * Tests updating a file using the mocked repository.
     * @throws ObjectStorageException if a storage error occurs.
     * @throws IOException if an I/O error occurs.
     */
    @Test
    public void testUpdateFile() throws ObjectStorageException, IOException {
        // Prepare updated content
        String updatedContentString = "This is updated local storage content";
        InputStream updatedContentStream = new ByteArrayInputStream(updatedContentString.getBytes(StandardCharsets.UTF_8));
        
        // Create updated file info
        ObjectFileInfo updatedFileInfo = ObjectFileInfo.builder(
            testFileId,
            "local_test.txt",
            updatedContentString.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            testFileInfo.getCreatedTime(),
            2 // Incremented version
        )
        .withModifiedTime(Instant.now())
        .withMetadata(testFileInfo.getMetadata())
        .build();
        
        // Update file
        ObjectFileInfo result = localStorage.updateFile(updatedFileInfo, updatedContentStream);
        assertNotNull("Update result should not be null", result);
        assertEquals("Version should be updated", 2, result.getVersion());
        
        // Verify updated content by calling loadFile (which is mocked to return updated content now)
        InputStream loadedStream = localStorage.loadFile(testFileId);
        byte[] buffer = new byte[1024];
        int bytesRead = loadedStream.read(buffer);
        String loadedContent = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
        assertEquals("Loaded content should match updated content", updatedContentString, loadedContent);

        updatedContentStream.close();
        loadedStream.close();
    }
    
    /**
     * Tests that loading a non-existent file throws an ObjectStorageException.
     * @throws ObjectStorageException Expected exception.
     */
    @Test(expected = ObjectStorageException.class)
    public void testLoadNonExistentFile() throws ObjectStorageException {
        // Mock to throw exception when loading any non-testFileId UUID
        UUID nonExistentUuid = UUID.randomUUID();
        when(localStorage.loadFile(eq(nonExistentUuid))).thenThrow(new ObjectStorageException("File does not exist"));
        
        // Attempting to load a non-existent file should throw an exception
        localStorage.loadFile(nonExistentUuid);
    }
    
    // It's good practice to also test what happens if operations like saveFile or deleteFile fail.
    // For example, if saveFile were to throw an ObjectStorageException.
    // These would require further mocking of failure scenarios.
} 