package com.pocketgov.storage.util;

import com.pocketgov.repository.datastructured.common.DataRecord;
import com.pocketgov.storage.model.StorageType;

import java.io.InputStream;

/**
 * This class is responsible for detecting the storage type based on the
 * standardized data transfer objects (InputStream for unstructured, DataRecord for structured).
 *
 * @author Zerun Li
 */
public class DataTypeDetector {

    /**
     * Detects the storage type based on the standardized data object type.
     * Assumes unstructured data is passed as InputStream and structured data as DataRecord.
     *
     * @param data The data object to analyze.
     * @return The detected StorageType (STRUCTURED or UNSTRUCTURED).
     * @throws IllegalArgumentException if the data type is neither InputStream nor DataRecord, or if data is null.
     */
    public static StorageType detectStorageType(Object data) {
        if (data == null) {
            // Or return a default like UNSTRUCTURED, depending on desired behavior for null
            throw new IllegalArgumentException("Input data cannot be null.");
        }

        if (data instanceof InputStream) {
            return StorageType.UNSTRUCTURED;
        } else if (data instanceof DataRecord) {
            return StorageType.STRUCTURED;
        } else {
            // If the convention is strictly followed, this case should ideally not happen.
            // Throwing an exception makes violations explicit.
            throw new IllegalArgumentException("Unsupported data type: " + data.getClass().getName() +
                    ". Expected InputStream or DataRecord.");
        }
    }
}
