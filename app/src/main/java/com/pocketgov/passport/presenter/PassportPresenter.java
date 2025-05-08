package com.pocketgov.passport.presenter;

import android.util.Log;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.passport.PassportContract; // Import the contract
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.engine.SearchEngine;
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
    private List<PassportInfo> cachedPassports; // Cache for passport list

    private SearchPresenter<PassportInfo> searchPresenter;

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

    // ------- Data Control, should not call view update --------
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

    // 新增：分页窗口加载方法
    @Override
    public List<PassportInfo> getPassportsByPageWindow(int currentPage, int pageSize, int windowSize) {
        // 确保缓存有数据
        if (cachedPassports == null) {
            cachedPassports = getAllPassports();
        }
        if (cachedPassports == null || cachedPassports.isEmpty()) {
            return Collections.emptyList();
        }
        int total = cachedPassports.size();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        // 计算窗口范围
        int startPage = Math.max(0, currentPage - windowSize);
        int endPage = Math.min(totalPages - 1, currentPage + windowSize);
        int fromIndex = startPage * pageSize;
        int toIndex = Math.min((endPage + 1) * pageSize, total);
        if (fromIndex >= toIndex) return Collections.emptyList();
        return new ArrayList<>(cachedPassports.subList(fromIndex, toIndex));
    }

    // ------- View Control --------
    @Override
    public void showPassport(){
        if (view == null) return;
        if (cachedPassports != null && !cachedPassports.isEmpty()) {
            view.displayPassportsInfo(cachedPassports);
        } else {
            view.showLoadingError("No passports available to display.");
        }
    }

    @Override
    public void detachView() {
        this.view = null; // Release the view reference
        Log.d(TAG, "View detached");
    }



    // Private methods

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