package com.pocketgov.passport.presenter;

import android.util.Log;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.passport.PassportContract;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.engine.SearchEngineFactory;
import com.pocketgov.search.presenter.SearchPresenter;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.util.IdGenerator;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of the PassportContract.Presenter interface.
 * Handles business logic for passport management, including loading, filtering, updating,
 * and deleting passport information. This class interacts with the storage layer
 * (via StorageContract) and the View (via PassportContract.View) to manage PassportInfo data.
 *
 * @author Zerun Li @u8014096
 */
public class PassportPresenter implements PassportContract.Presenter { // Implement Presenter

    private static final String TAG = "PassportPresenter";
    // Define a fixed UUID for the list of passports.
    private static final UUID PASSPORT_LIST_UUID = IdGenerator.generateNameBasedUuid("user_passport_collection");
    private static final Type PASSPORT_LIST_TYPE = new TypeToken<List<PassportInfo>>() {
    }.getType();

    private final StorageContract storageContract;
    private PassportContract.View view; // Add reference to the View
    private List<PassportInfo> cachedPassports; // Cache for passport list

    private final SearchPresenter<PassportInfo> searchPresenter;

    /**
     * Constructor for PassportPresenter.
     *
     * @param storageContract The storage contract implementation to use for data operations.
     * @param view            The view associated with this presenter.
     */
    public PassportPresenter(StorageContract storageContract, PassportContract.View view) {
        this.storageContract = storageContract;
        this.view = view;
        this.searchPresenter = new SearchPresenter<>(SearchEngineFactory.forPassport());
    }

    // Public methods

    /**
     * Loads passport data from storage and updates the cache.
     * This method does not update the view directly.
     */
    @Override
    public void loadPassports() {
        if (view == null) return;

        try {
            List<PassportInfo> passports = getAllPassportsFromStorage();
            cachedPassports = new ArrayList<>(passports); // Cache the loaded data
        } catch (Exception e) {
            Log.e(TAG, "Exception occurred while loading passports", e);
            cachedPassports = Collections.emptyList(); // Cache empty list on error
            view.showLoadingError("An error occurred while loading passports: " + e.getMessage());
        }
    }

    /**
     * Retrieves all passports, either from cache or from storage if cache is empty.
     *
     * @return A list of all passports
     */
    @Override
    public List<PassportInfo> getAllPassports() {
        if (cachedPassports != null) {
            Log.d(TAG, "Returning cached passports. Size: " + cachedPassports.size());
            return new ArrayList<>(cachedPassports); // Return a copy to prevent external modification
        }
        Log.d(TAG, "Cache miss. Reading passports from storage.");
        try {
            List<PassportInfo> passports = getAllPassportsFromStorage();
            cachedPassports = new ArrayList<>(passports); // Cache the loaded data
            return passports;
        } catch (Exception e) {
            Log.e(TAG, "Error retrieving all passports from storage", e);
            cachedPassports = Collections.emptyList(); // Cache empty list on error
            return Collections.emptyList(); // Return empty list on error
        }
    }

    /**
     * Returns a filtered list of passports based on the search query.
     * Uses the search presenter to perform the actual search.
     *
     * @param query The search query string
     * @return A filtered list of passports matching the query
     */
    @Override
    public List<PassportInfo> getFilteredPassports(String query) {
        if (cachedPassports == null || cachedPassports.isEmpty()) {
            return Collections.emptyList(); // Return empty list if no passports are cached
        }

        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(cachedPassports);
            // todo: warning message
        }

        try {
            return searchPresenter.performSearch(query, cachedPassports);
        } catch (Exception e) {
            Log.e(TAG, "Error during search operation", e);
            return Collections.emptyList(); // Return empty list on error
        }
    }

    /**
     * Get error messages from the search operation.
     * Change the type from Set<String> to String to be displayed.
     *
     * @return a String containing error messages from the search operation.
     * @author Ying Chang @u7905019
     */
    public String getErrorResult(){
        // Get error String set from searchPresenter.
        Set<String> errorSet = searchPresenter.getErrorList();
        StringBuilder errorMsg = new StringBuilder();
        // Display errors (Here, assuming you have a TextView to display errors)
        if (errorSet.size()!=0) {
            errorMsg = new StringBuilder("Search Errors:\n");
            for (String error : errorSet) {
                errorMsg.append("- ").append(error).append("\n");
            }
        }
        return errorMsg.toString();
    }


    /**
     * Updates the passport list with new or modified passport information.
     * This method merges the provided passports with the existing ones,
     * using passport number as the unique identifier.
     *
     * @param passportsToUpdate List of passports to add or update
     */
    @Override
    public void updatePassports(List<PassportInfo> passportsToUpdate) {
        if (view == null) return;
        if (passportsToUpdate == null || passportsToUpdate.isEmpty()) {
            view.showUpdateSuccess(); // Nothing to update, consider it success
            return;
        }

        try {
            // Fetch current passports, prefer cache if available and valid, otherwise read internal
            List<PassportInfo> currentPassports = (cachedPassports != null) ? new ArrayList<>(cachedPassports) : getAllPassportsFromStorage();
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
            boolean success = saveAllPassportsToStorage(mergedList);

            if (success) {
                cachedPassports = new ArrayList<>(mergedList); // Update cache
                view.showUpdateSuccess();
            } else {
                view.showUpdateFailure("Failed to save updated passport list.");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error during passport update process", e);
            view.showUpdateFailure("An error occurred during update: " + e.getMessage());
        }
    }

    /**
     * Deletes a passport from the list.
     * The passport is identified by its passport number.
     *
     * @param passportToDelete The passport to delete
     */
    @Override
    public void deletePassport(PassportInfo passportToDelete) {
        if (view == null) return;
        if (passportToDelete == null || passportToDelete.getPassportNumber() == null) {
            view.showDeleteSuccess(); // Nothing specific to delete, consider it success
            return;
        }

        try {
            List<PassportInfo> currentPassports = (cachedPassports != null) ? new ArrayList<>(cachedPassports) : getAllPassportsFromStorage();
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
            boolean success = saveAllPassportsToStorage(updatedList);
            if (success) {
                cachedPassports = new ArrayList<>(updatedList); // Update cache
                view.showDeleteSuccess();
            } else {
                view.showDeleteFailure("Failed to save list after deleting passport.");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error during passport delete process", e);
            view.showDeleteFailure("An error occurred during deletion: " + e.getMessage());
        }
    }

    /**
     * Retrieves a subset of passports based on pagination parameters.
     * This method implements a windowed pagination approach, returning
     * passports within a window around the current page.
     *
     * @param currentPage The current page number (0-based)
     * @param pageSize    The number of items per page
     * @param windowSize  The number of pages before and after the current page to include
     * @return A list of passports within the specified window
     */
    @Override
    public List<PassportInfo> getPassportsByPageWindow(int currentPage, int pageSize, int windowSize) {
        // Ensure cache has data
        if (cachedPassports == null) {
            cachedPassports = getAllPassports();
        }
        if (cachedPassports == null || cachedPassports.isEmpty()) {
            return Collections.emptyList();
        }
        int total = cachedPassports.size();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        // Calculate window range
        int startPage = Math.max(0, currentPage - windowSize);
        int endPage = Math.min(totalPages - 1, currentPage + windowSize);
        int fromIndex = startPage * pageSize;
        int toIndex = Math.min((endPage + 1) * pageSize, total);
        if (fromIndex >= toIndex) return Collections.emptyList();
        return new ArrayList<>(cachedPassports.subList(fromIndex, toIndex));
    }

    /**
     * Displays the cached passports in the view.
     * If no passports are available, shows an error message.
     */
    @Override
    public void showPassport() {
        if (view == null) return;
        if (cachedPassports != null && !cachedPassports.isEmpty()) {
            view.displayPassportsInfo(cachedPassports);
        } else {
            view.showLoadingError("No passports available to display.");
        }
    }

    /**
     * Detaches the view from this presenter.
     * Should be called when the activity is destroyed to prevent memory leaks.
     */
    @Override
    public void detachView() {
        this.view = null; // Release the view reference
        Log.d(TAG, "View detached");
    }

    // Private methods

    /**
     * Retrieves all passports from storage.
     *
     * @return A list of all passports from storage
     * @throws RuntimeException if the operation fails
     */
    private List<PassportInfo> getAllPassportsFromStorage() {
        StorageRequest<List<PassportInfo>> request = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .classType(PASSPORT_LIST_TYPE)
                .build();
        try {
            StorageResponse<List<PassportInfo>> response = storageContract.executeRequest(request);
            if (response.isSuccess() && response.getData() != null) {
                // Do not update cache here directly.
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
     * Saves all passports to storage.
     *
     * @param passports The list of passports to save
     * @return true if the operation was successful, false otherwise
     * @throws RuntimeException if the operation fails
     */
    private boolean saveAllPassportsToStorage(List<PassportInfo> passports) {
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
            if (response.isSuccess()) {
                cachedPassports = new ArrayList<>(passports); // Update cache with the saved list
            }
            return response.isSuccess();
        } catch (Exception e) {
            Log.e(TAG, "Exception during internal passport save", e);
            // Propagate exception to let caller handle view notification
            throw new RuntimeException("Failed to save passport list internally", e);
        }
    }
}