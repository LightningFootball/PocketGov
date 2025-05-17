package pocketgov.repository.datastructured;

import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import org.junit.Before;
import org.junit.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import pocketgov.repository.mockClasses.MockDataStorageRepository;

import static org.junit.Assert.*;

/**
 * Unit tests for implementations of the {@link DataStorageRepository} interface.
 * It uses a mock implementation {@link MockDataStorageRepository} for testing.
 *
 * @author Zerun Li
 */
public class DataStorageRepositoryTest {

    private DataStorageRepository dataStorage;

    @Before
    public void setUp() {
        dataStorage = new MockDataStorageRepository();
    }

    /**
     * Tests writing and reading a simple String.
     */
    @Test
    public void testWriteAndReadString() {
        // Test writing and reading a simple string
        UUID uuid = UUID.randomUUID();
        String testData = "Test Data";
        
        // Write data
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("Write should be successful", writeResult);
        
        // Read data
        String readData = dataStorage.read(uuid, String.class);
        assertNotNull("Read data should not be null", readData);
        assertEquals("Read data should match written data", testData, readData);
    }
    
    /**
     * Tests writing and reading an Integer.
     */
    @Test
    public void testWriteAndReadInteger() {
        // Test writing and reading an integer
        UUID uuid = UUID.randomUUID();
        Integer testData = 12345;
        
        // Write data
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("Write should be successful", writeResult);
        
        // Read data
        Integer readData = dataStorage.read(uuid, Integer.class);
        assertNotNull("Read data should not be null", readData);
        assertEquals("Read data should match written data", testData, readData);
    }
    
    /**
     * Tests writing and reading a complex object (TestPerson).
     */
    @Test
    public void testWriteAndReadComplexObject() {
        // Test writing and reading a complex object
        UUID uuid = UUID.randomUUID();
        TestPerson testData = new TestPerson("John Doe", 30, Instant.now());
        
        // Write data
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("Write should be successful", writeResult);
        
        // Read data
        TestPerson readData = dataStorage.read(uuid, TestPerson.class);
        assertNotNull("Read data should not be null", readData);
        assertEquals("Name should match", testData.getName(), readData.getName());
        assertEquals("Age should match", testData.getAge(), readData.getAge());
        assertEquals("Creation time should match", testData.getCreatedAt().toString(), readData.getCreatedAt().toString());
    }
    
    /**
     * Tests writing and reading a List of Strings.
     */
    @Test
    public void testWriteAndReadList() {
        // Test writing and reading a list
        UUID uuid = UUID.randomUUID();
        List<String> testData = Arrays.asList("Item1", "Item2", "Item3");
        
        // Write data
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("Write should be successful", writeResult);
        
        // Read data - using TypeToken to get the generic type
        List<String> readData = dataStorage.read(uuid, new com.google.gson.reflect.TypeToken<List<String>>(){}.getType());
        assertNotNull("Read data should not be null", readData);
        assertEquals("List size should match", testData.size(), readData.size());
        assertEquals("List content should match", testData, readData);
    }
    
    /**
     * Tests writing and reading a Map.
     */
    @Test
    public void testWriteAndReadMap() {
        // Test writing and reading a map
        UUID uuid = UUID.randomUUID();
        Map<String, Object> testData = new HashMap<>();
        testData.put("name", "Jane Doe");
        testData.put("age", 30);
        testData.put("isActive", true);
        
        // Write data
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("Write should be successful", writeResult);
        
        // Read data
        Map<String, Object> readData = dataStorage.read(uuid, 
                new com.google.gson.reflect.TypeToken<Map<String, Object>>(){}.getType());
        assertNotNull("Read data should not be null", readData);
        assertEquals("Map size should match", testData.size(), readData.size());
        assertEquals("Name value should match", testData.get("name"), readData.get("name"));
        assertEquals("Map content should contain all keys", testData.keySet(), readData.keySet());
    }
    
    /**
     * Tests deleting data.
     */
    @Test
    public void testDelete() {
        // Test deleting data
        UUID uuid = UUID.randomUUID();
        String testData = "Data to be deleted";
        
        // Write data
        dataStorage.write(uuid, testData);
        
        // Verify data exists
        String readData = dataStorage.read(uuid, String.class);
        assertNotNull("Data should exist before deletion", readData);
        
        // Delete data
        boolean deleteResult = dataStorage.delete(uuid);
        assertTrue("Delete should be successful", deleteResult);
        
        // Verify data has been deleted
        readData = dataStorage.read(uuid, String.class);
        assertNull("Data should be deleted", readData);
    }
    
    /**
     * Tests attempting to delete non-existent data.
     */
    @Test
    public void testDeleteNonExistentData() {
        // Test deleting non-existent data
        UUID uuid = UUID.randomUUID();
        
        // Attempt to delete non-existent data
        boolean deleteResult = dataStorage.delete(uuid);
        assertFalse("Deleting non-existent data should return false", deleteResult);
    }
    
    /**
     * Tests attempting to read non-existent data.
     */
    @Test
    public void testReadNonExistentData() {
        // Test reading non-existent data
        UUID uuid = UUID.randomUUID();
        
        // Attempt to read non-existent data
        String readData = dataStorage.read(uuid, String.class);
        assertNull("Reading non-existent data should return null", readData);
    }
    
    /**
     * Tests overwriting existing data.
     */
    @Test
    public void testOverwriteData() {
        // Test overwriting existing data
        UUID uuid = UUID.randomUUID();
        String originalData = "Original Data";
        String newData = "New Data";
        
        // Write original data
        dataStorage.write(uuid, originalData);
        
        // Overwrite with new data
        boolean writeResult = dataStorage.write(uuid, newData);
        assertTrue("Overwrite should be successful", writeResult);
        
        // Read data and verify it's the new data
        String readData = dataStorage.read(uuid, String.class);
        assertEquals("Data should be overwritten with the new value", newData, readData);
    }
    
    /**
     * Simple POJO class for testing purposes.
     */
    public static class TestPerson {
        private String name;
        private int age;
        private Instant createdAt;
        
        // No-argument constructor for deserialization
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