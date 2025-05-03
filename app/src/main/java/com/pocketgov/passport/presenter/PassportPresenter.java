package com.pocketgov.passport.presenter;

import android.util.Log;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.passport.PassportContract; // Import the contract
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
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of the PassportContract.Presenter interface.
 * Interacts with the storage layer (via StorageContract) and the View (via PassportContract.View)
 * to manage PassportInfo data.
 *
 * @author Zerun Li
 */
public class PassportPresenter implements PassportContract.Presenter { // Implement Presenter

    private static final String TAG = "PassportPresenter";
    // Define a fixed UUID for the list of passports.
    private static final UUID PASSPORT_LIST_UUID = IdGenerator.generateNameBasedUuid("user_passport_collection");
    private static final Type PASSPORT_LIST_TYPE = new TypeToken<List<PassportInfo>>() {}.getType();

    private final StorageContract storageContract;
    private PassportContract.View view; // Add reference to the View

    /**
     * Constructor for PassportPresenter.
     *
     * @param storageContract The storage contract implementation to use for data operations.
     * @param view            The view associated with this presenter.
     */
    public PassportPresenter(StorageContract storageContract, PassportContract.View view) {
        this.storageContract = storageContract;
        this.view = view;
    }

    /**
     * Loads all passport information records and updates the view.
     */
    @Override
    public void loadPassports() {
        if (view == null) return;

        StorageRequest<List<PassportInfo>> request = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .classType(PASSPORT_LIST_TYPE)
                .build();

        try {
            StorageResponse<List<PassportInfo>> response = storageContract.executeRequest(request);
            if (response.isSuccess() && response.getData() != null) {
                view.showPassports(response.getData());
            } else {
                // If the data doesn't exist or read failed, show empty list or error
                Log.w(TAG, "Failed to load passports or list is empty. Message: " + response.getMessage());
                view.showPassports(Collections.emptyList()); // Show empty list
                // Optionally, show a specific error message if the failure was significant
                if (!response.isSuccess()) {
                    view.showLoadingError("Failed to load passports: " + response.getMessage());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception occurred while loading passports", e);
            view.showLoadingError("An error occurred while loading passports: " + e.getMessage());
        }
    }

    /**
     * Updates passport information. Merges the provided list with the existing data.
     * Notifies the view about the operation result.
     *
     * @param passportsToUpdate A list of PassportInfo objects to add or update.
     */
    @Override
    public void updatePassports(List<PassportInfo> passportsToUpdate) {
        if (view == null) return;
        if (passportsToUpdate == null || passportsToUpdate.isEmpty()) {
            view.showUpdateSuccess(); // Nothing to update, consider it success
            return;
        }

        try {
            // Fetch current passports (internal call, doesn't update view directly)
            List<PassportInfo> currentPassports = readAllPassportsInternal();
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
            boolean success = saveAllPassportsInternal(mergedList);

            if (success) {
                view.showUpdateSuccess();
                // Optionally reload and show updated list
                // loadPassports();
            } else {
                view.showUpdateFailure("Failed to save updated passport list.");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error during passport update process", e);
            view.showUpdateFailure("An error occurred during update: " + e.getMessage());
        }
    }

    /**
     * Deletes a specific passport information record.
     * Notifies the view about the operation result.
     *
     * @param passportToDelete The PassportInfo object to delete.
     */
    @Override
    public void deletePassport(PassportInfo passportToDelete) {
        if (view == null) return;
        if (passportToDelete == null || passportToDelete.getPassportNumber() == null) {
            view.showDeleteSuccess(); // Nothing specific to delete, consider it success
            return;
        }

        try {
            List<PassportInfo> currentPassports = readAllPassportsInternal();
            if (currentPassports == null || currentPassports.isEmpty()) {
                view.showDeleteSuccess(); // List is already empty or couldn't be read
                return;
            }

            // Filter out the passport to delete
            List<PassportInfo> updatedList = currentPassports.stream()
                    .filter(p -> p != null && !passportToDelete.getPassportNumber().equals(p.getPassportNumber()))
                    .collect(Collectors.toList());

            // If the list size hasn't changed, the passport wasn't found
            if (updatedList.size() == currentPassports.size()) {
                view.showDeleteSuccess(); // Passport not found is success for delete
                return;
            }

            // Save the modified list
            boolean success = saveAllPassportsInternal(updatedList);
            if (success) {
                view.showDeleteSuccess();
                // Optionally reload and show updated list
                // loadPassports();
            } else {
                view.showDeleteFailure("Failed to save list after deleting passport.");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error during passport delete process", e);
            view.showDeleteFailure("An error occurred during deletion: " + e.getMessage());
        }
    }

    /**
     * Detaches the view from the presenter.
     */
    @Override
    public void detachView() {
        this.view = null; // Release the view reference
        Log.d(TAG, "View detached");
    }

    // --- Internal Helper Methods for Storage Interaction --- //

    /**
     * Internal method to read all passports without updating the view.
     * Used by update and delete operations.
     */
    private List<PassportInfo> readAllPassportsInternal() {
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
                Log.w(TAG, "Internal read failed or data is null. Message: " + response.getMessage());
                return Collections.emptyList(); // Return empty list on failure or no data
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception during internal passport read", e);
            // Propagate exception to let caller handle view notification
            throw new RuntimeException("Failed to retrieve passport list internally", e);
        }
    }

    /**
     * Internal method to save the entire list of passports.
     */
    private boolean saveAllPassportsInternal(List<PassportInfo> passports) {
        StorageRequest<List<PassportInfo>> request = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .data(passports)
                .build();
        try {
            StorageResponse<List<PassportInfo>> response = storageContract.executeRequest(request);
            if (!response.isSuccess()) {
                Log.e(TAG, "Internal save failed. Message: " + response.getMessage());
            }
            return response.isSuccess();
        } catch (Exception e) {
            Log.e(TAG, "Exception during internal passport save", e);
            // Propagate exception to let caller handle view notification
            throw new RuntimeException("Failed to save passport list internally", e);
        }
    }
}