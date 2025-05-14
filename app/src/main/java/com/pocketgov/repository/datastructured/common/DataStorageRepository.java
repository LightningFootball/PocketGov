package com.pocketgov.repository.datastructured.common;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Defines the structured data storage operation interface
 * This interface specifies methods for basic CRUD operations on data records
 * in the structured data storage system.
 * 
 * @author Zerun Li @u8014096
 */
public interface DataStorageRepository {

    /**
     * Save data to the structured storage
     * 
     * @param uuid Unique identifier for the data record
     * @param data Data object to be saved
     * @return true if save operation was successful, otherwise false
     */
    <T> boolean write(UUID uuid, T data);

    /**
     * Read data record by its unique identifier
     * 
     * @param uuid Unique identifier for the data record
     * @param type Runtime type information for the data record
     * @return The requested data object of type T, or null if not found
     */
    <T> T read(UUID uuid, java.lang.reflect.Type type);

    /**
     * Delete data record from storage
     * 
     * @param key Unique identifier for the data record to be deleted
     * @return true if delete operation was successful, otherwise false
     */
    boolean delete(UUID key);
}