package com.pocketgov.passport.service;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.util.IdGenerator;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of the PassportService interface.
 * Interacts with the storage layer to manage PassportInfo data.
 * 
 * @author Zerun Li
 */
public class PassportServiceImpl implements PassportService {

    // Define a fixed UUID for the list of passports.
    private static final UUID PASSPORT_LIST_UUID = IdGenerator.generateNameBasedUuid("user_passport_collection");
    private static final Type PASSPORT_LIST_TYPE = new TypeToken<List<PassportInfo>>() {}.getType();

    private final StorageContract storageContract;

    /**
     * Constructor for PassportServiceImpl.
     *
     * @param storageContract The storage contract implementation to use for data operations.
     */
    public PassportServiceImpl(StorageContract storageContract) {
        this.storageContract = storageContract;
    }

    /**
     * Retrieves all passport information records.
     *
     * @return A list of all PassportInfo objects, or an empty list if none are found.
     *
     * @throws RuntimeException if there's an error during the retrieval process.
     */
    @Override
    public List<PassportInfo> getAllPassports() {
        StorageRequest<List<PassportInfo>> request = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .classType(PASSPORT_LIST_TYPE)
                .build();

        try {
            StorageResponse<List<PassportInfo>> response = storageContract.executeRequest(request);
            if (response.isSuccess() && response.getData() != null) {
                return response.getData();
            } else {
                // If the data doesn't exist, return an empty list
                return Collections.emptyList();
            }
        } catch (Exception e) {
            // Consider logging the exception here if needed for debugging, but requirements state no logging.
            throw new RuntimeException("Failed to retrieve passport list", e);
        }
    }

    /**
     * Updates passport information. Merges the provided list with the existing data.
     * If a passport with the same identifier already exists, it will be overwritten by the one in the input list.
     *
     * @param passportsToUpdate A list of PassportInfo objects to add or update.
     * @return true if the update operation was successful, false otherwise.
     */
    @Override
    public boolean updatePassports(List<PassportInfo> passportsToUpdate) {
        if (passportsToUpdate == null || passportsToUpdate.isEmpty()) {
            return true; // Nothing to update
        }

        try {
            List<PassportInfo> currentPassports = getAllPassports();
            Map<String, PassportInfo> passportMap = new HashMap<>();

            // Populate map with current passports
            if (currentPassports != null) {
                for (PassportInfo p : currentPassports) {
                    if (p != null && p.getPassportNumber() != null) {
                        passportMap.put(p.getPassportNumber(), p);
                    }
                }
            }

            // Add/update with new passports
            for (PassportInfo pUpdate : passportsToUpdate) {
                if (pUpdate != null && pUpdate.getPassportNumber() != null) {
                    passportMap.put(pUpdate.getPassportNumber(), pUpdate);
                }
            }

            // Convert map back to list and save
            List<PassportInfo> mergedList = new ArrayList<>(passportMap.values());
            return saveAllPassports(mergedList);

        } catch (RuntimeException e) {
            // Rethrow or handle specific update failure
            // saveAllPassports already throws RuntimeException on failure
            System.err.println("Error during passport update process: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a specific passport information record.
     *
     * @param passportToDelete The PassportInfo object to delete (matching is based on the identifier, e.g., passport number).
     * @return true if the deletion was successful (or if the passport didn't exist), false otherwise.
     */
    @Override
    public boolean deletePassport(PassportInfo passportToDelete) {
        if (passportToDelete == null || passportToDelete.getPassportNumber() == null) {
            return true; // Nothing specific to delete
        }

        try {
            List<PassportInfo> currentPassports = getAllPassports();
            if (currentPassports == null || currentPassports.isEmpty()) {
                return true; // List is already empty or couldn't be read
            }

            // Filter out the passport to delete
            List<PassportInfo> updatedList = currentPassports.stream()
                    .filter(p -> p != null && !passportToDelete.getPassportNumber().equals(p.getPassportNumber()))
                    .collect(Collectors.toList());

            // If the list size hasn't changed, the passport wasn't found, which is considered success for delete
            if (updatedList.size() == currentPassports.size()) {
                return true;
            }

            // Save the modified list
            return saveAllPassports(updatedList);

        } catch (RuntimeException e) {
            // Rethrow or handle specific delete failure
            System.err.println("Error during passport delete process: " + e.getMessage());
            return false;
        }
    }

    /**
     * Saves the entire list of passports. This overwrites the existing list.
     * Consider adding methods to add/update individual passports for better granularity.
     *
     * @param passports The list of PassportInfo objects to save.
     * @return true if the save operation was successful, false otherwise.
     */
    public boolean saveAllPassports(List<PassportInfo> passports) {
        StorageRequest<List<PassportInfo>> request = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .data(passports)
                .build();

        try {
            StorageResponse<List<PassportInfo>> response = storageContract.executeRequest(request);
            return response.isSuccess();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save passport list", e);
        }
    }
}