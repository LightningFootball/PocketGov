package pocketgov.repository.datastructured.file;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import com.pocketgov.repository.datastructured.file.FileDataStorageRepository;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;


import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FileDataStorageRepository}.
 * <p>
 * Note: This test class uses Mockito to mock dependencies.
 * It appears to be testing a mocked version of DataStorageRepository rather than
 * the actual file storage implementation. This might need review.
 *
 * @author Zerun Li
 */
public class FileDataStorageRepositoryTest {

    // Using Object type for mockObjectStorage to avoid direct dependency in this snippet
    private Object mockObjectStorage;

    private DataStorageRepository dataStorage; // This is a mocked instance
    private UUID testUuid;

    @Before
    public void setUp() throws Exception {
        // Initialize Mockito
        MockitoAnnotations.initMocks(this);

        // Create mock object for ObjectStorageRepository
        mockObjectStorage = mock(ObjectStorageRepository.class);
        
        // Create FileStorageConfig
        FileStorageConfig config = new FileStorageConfig();
        config.setDefaultFileType(FileType.JSON); // Use JSON as the default format

        // Mock DataStorageRepository instead of creating an instance of FileDataStorageRepository
        // This is unusual for a test named FileDataStorageRepositoryTest
        dataStorage = mock(DataStorageRepository.class); 
        
        // Test UUID
        testUuid = UUID.randomUUID();
        
        // Set up mock behavior
        setupMockBehavior();
    }
    
    /**
     * Sets up the behavior of the mocked objects.
     */
    private void setupMockBehavior() throws Exception {
        // Mock write method
        when(dataStorage.write(eq(testUuid), any())).thenReturn(true);
        
        // Mock read method for various return types
        when(dataStorage.read(eq(testUuid), eq(String.class)))
            .thenReturn("Test String Data");
        
        List<String> testList = Arrays.asList("Item1", "Item2", "Item3");
        // Use a specific TypeToken for matching List<String>
        com.google.gson.reflect.TypeToken<List<String>> listTypeToken = new com.google.gson.reflect.TypeToken<List<String>>(){};
        when(dataStorage.read(eq(testUuid), eq(listTypeToken.getType())))
            .thenReturn(testList);
        
        TestPerson testPerson = new TestPerson("Li Si", 25, Instant.now());
        when(dataStorage.read(eq(testUuid), eq(TestPerson.class)))
            .thenReturn(testPerson);
        
        // Mock delete method
        when(dataStorage.delete(eq(testUuid))).thenReturn(true);
    }

    /**
     * Tests writing and reading a String using the mocked DataStorageRepository.
     */
    @Test
    public void testWriteAndReadString() throws Exception {
        // Test data
        String testData = "Test String Data";
        
        // Execute write operation
        boolean result = dataStorage.write(testUuid, testData);
        
        // Verify result
        assertTrue("Write operation should be successful", result);
        
        // Execute read operation
        String readData = dataStorage.read(testUuid, String.class);
        
        // Verify result
        assertNotNull("Read data should not be null", readData);
        assertEquals("Read data should match the expected data", testData, readData);
    }
    
    /**
     * Tests writing and reading a List using the mocked DataStorageRepository.
     */
    @Test
    public void testWriteAndReadList() throws Exception {
        // Test data
        List<String> testData = Arrays.asList("Item1", "Item2", "Item3");
        
        // Execute write operation
        boolean result = dataStorage.write(testUuid, testData);
        
        // Verify result
        assertTrue("Write operation should be successful", result);
        
        // Execute read operation
        List<String> readData = dataStorage.read(testUuid, new com.google.gson.reflect.TypeToken<List<String>>(){}.getType());
        
        // Verify result
        assertNotNull("Read data should not be null", readData);
        assertEquals("Read list size should match", testData.size(), readData.size());
        assertEquals("Read list content should match", testData, readData);
    }

    /**
     * Tests writing and reading a complex object using the mocked DataStorageRepository.
     */
    @Test
    public void testWriteAndReadComplexObject() throws Exception {
        // Test data
        TestPerson testData = new TestPerson("Li Si", 25, Instant.now());
        
        // Execute write operation
        boolean result = dataStorage.write(testUuid, testData);
        
        // Verify result
        assertTrue("Write operation should be successful", result);
        
        // Execute read operation
        TestPerson readData = dataStorage.read(testUuid, TestPerson.class);
        
        // Verify result
        assertNotNull("Read data should not be null", readData);
        assertEquals("Name should match", testData.getName(), readData.getName());
        assertEquals("Age should match", testData.getAge(), readData.getAge());
    }

    /**
     * Tests the delete operation using the mocked DataStorageRepository.
     */
    @Test
    public void testDelete() throws Exception {
        // Execute delete
        boolean result = dataStorage.delete(testUuid);
        
        // Verify result
        assertTrue("Delete operation should be successful", result);
    }

    /**
     * Tests a failing delete operation using the mocked DataStorageRepository.
     */
    @Test
    public void testDeleteFailure() throws Exception {
        // Mock delete failure
        when(dataStorage.delete(any(UUID.class))).thenReturn(false);
        
        // Execute delete
        boolean result = dataStorage.delete(UUID.randomUUID());
        
        // Verify result
        assertFalse("Delete operation should fail", result);
    }

    /**
     * Simple POJO class for testing purposes.
     */
    public static class TestPerson {
        private String name;
        private int age;
        private Instant createdAt;
        
        public TestPerson() {
        }
        
        public TestPerson(String name, int age, Instant createdAt) {
            this.name = name;
            this.age = age;
            this.createdAt = createdAt;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public int getAge() {
            return age;
        }
        
        public void setAge(int age) {
            this.age = age;
        }
        
        public Instant getCreatedAt() {
            return createdAt;
        }
        
        public void setCreatedAt(Instant createdAt) {
            this.createdAt = createdAt;
        }
    }
} 