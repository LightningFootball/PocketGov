package com.pocketgov.repository.objectstorage.common;

/**
 * 对象存储操作异常
 *
 * @author Zerun Li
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