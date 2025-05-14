package com.pocketgov.storage.model;

/**
 * Enumeration of storage operation types.
 *
 * @author Zerun Li @u8014096
 */
public enum OperationType {
    /**
     * Read operation.
     */
    READ,
    
    /**
     * Write operation.
     */
    WRITE,
    
    /**
     * Delete operation.
     */
    DELETE,
    
    /**
     * Unknown operation.
     */
    UNKNOWN
}
