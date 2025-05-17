package com.pocketgov.repository.objectstorage.common;

/**
 * Object storage operation exception
 *
 * @author Zerun Li @u8014096
 */
public class ObjectStorageException extends Exception {

    public ObjectStorageException(String message) {
        super(message);
    }

    public ObjectStorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public ObjectStorageException(Throwable cause) {
        super(cause);
    }
}