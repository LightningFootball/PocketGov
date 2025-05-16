package pocketgov.repository.mockClasses;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.pocketgov.repository.datastructured.common.DataStorageRepository;

import java.lang.reflect.Type;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mock implementation of the data storage repository for testing
 * <p>
 * This class provides an in-memory structured data storage implementation for unit testing
 *
 * @author Zerun Li
 */
public class MockDataStorageRepository implements DataStorageRepository {

    private final Map<UUID, String> dataStore = new HashMap<>();
    private final Gson gson;

    /**
     * Constructor
     */
    public MockDataStorageRepository() {
        // Create Gson instance with type adapters to support serialization of special types
        gson = new GsonBuilder()
                .registerTypeAdapter(Instant.class, new InstantTypeAdapter())
                .registerTypeAdapter(UUID.class, new UUIDTypeAdapter())
                .create();
    }

    @Override
    public <T> boolean write(UUID uuid, T data) {
        try {
            // Serialize object to JSON string
            String jsonData = gson.toJson(data);
            dataStore.put(uuid, jsonData);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public <T> T read(UUID uuid, Type type) {
        String jsonData = dataStore.get(uuid);
        if (jsonData == null) {
            return null;
        }
        
        try {
            // Deserialize from JSON string to object
            return gson.fromJson(jsonData, type);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean delete(UUID key) {
        if (!dataStore.containsKey(key)) {
            return false;
        }
        dataStore.remove(key);
        return true;
    }
    
    // Helper methods for testing
    
    /**
     * Clears all stored data
     */
    public void clear() {
        dataStore.clear();
    }
    
    /**
     * Gets the number of items stored
     * 
     * @return The number of stored items
     */
    public int getStoredItemCount() {
        return dataStore.size();
    }
    
    /**
     * Checks if data with the specified UUID exists
     * 
     * @param uuid The UUID to check
     * @return true if data exists, false otherwise
     */
    public boolean contains(UUID uuid) {
        return dataStore.containsKey(uuid);
    }
    
    /**
     * Instant type adapter for Gson serialization and deserialization
     */
    private static class InstantTypeAdapter implements com.google.gson.JsonSerializer<Instant>,
            com.google.gson.JsonDeserializer<Instant> {
        
        @Override
        public com.google.gson.JsonElement serialize(Instant src, java.lang.reflect.Type typeOfSrc,
                                                  com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }
        
        @Override
        public Instant deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type typeOfT,
                                 com.google.gson.JsonDeserializationContext context)
                                 throws com.google.gson.JsonParseException {
            return Instant.parse(json.getAsString());
        }
    }
    
    /**
     * UUID type adapter for Gson serialization and deserialization
     */
    private static class UUIDTypeAdapter implements com.google.gson.JsonSerializer<UUID>,
            com.google.gson.JsonDeserializer<UUID> {
        
        @Override
        public com.google.gson.JsonElement serialize(UUID src, java.lang.reflect.Type typeOfSrc,
                                                  com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }
        
        @Override
        public UUID deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type typeOfT,
                              com.google.gson.JsonDeserializationContext context)
                              throws com.google.gson.JsonParseException {
            return UUID.fromString(json.getAsString());
        }
    }
} 