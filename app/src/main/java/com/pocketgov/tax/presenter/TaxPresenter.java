package com.pocketgov.tax.presenter;

import android.util.Log;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.engine.SearchEngineFactory;
import com.pocketgov.search.presenter.SearchPresenter;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.tax.model.Tax;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.tax.util.TaxContract;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * TaxPresenter is the implementation of the TaxContract.Presenter interface,
 * responsible for managing the flow of tax-related information between the view (UI)
 * and the underlying storage. It handles actions such as submitting tax returns,
 * deleting tax records, updating tax information, and retrieving stored tax records.
 */
public class TaxPresenter implements TaxContract.Presenter {
    private Tax tax;
    private final StorageContract storageContract;
    private final SearchPresenter<TaxInfo> searchPresenter;
    private List<TaxInfo> cachedTaxInfos= loadAllTaxInfos();; // Cache for passport list
    private static final String TAG = "TaxPresenter";
   // private final SearchPresenter<TaxInfo> searchPresenter;


    private TaxContract.View view; // View can be detached

    /**
     * Constructs a new TaxPresenter with the given StorageContract dependency.
     *
     * @param storageContract the StorageContract used for storage operations
     */
    public TaxPresenter(StorageContract storageContract, TaxContract.View view) {
        this.storageContract = storageContract;
        this.view = view;
        this.searchPresenter = new SearchPresenter<>(SearchEngineFactory.forTax());
        this.tax = new Tax(storageContract);
    }

    /**
     * Loads all stored TaxInfo records and pasFses them to the View for display.
     */
    @Override
    public List<TaxInfo> loadAllTaxInfos() {
        if (tax == null) {
            Log.e(TAG, "Tax object in TaxPresenter is null. This might be due to an error in the constructor, possibly during SearchPresenter initialization.");
            if (view != null) {
                view.showError("Fatal error: Tax module not initialized correctly.");
            }
            return Collections.emptyList();
        }
        // Ensure data is loaded from storage into the Tax object's internal list.
        tax.readAllTaxInfos(); 
        List<TaxInfo> allTaxInfoList = tax.getTaxInfoList();
        
        if (allTaxInfoList == null) {
            Log.e(TAG, "tax.getTaxInfoList() returned null after readAllTaxInfos()");
            if (view != null) {
                view.showError("Failed to load tax data.");
            }
            return Collections.emptyList();
        }
        
        return allTaxInfoList;
    }

    /**
     * Submits a new tax return by saving the provided TaxInfo to the storage.
     *
     * @param taxInfoToSubmit the TaxInfo object containing the tax return data
     */
    @Override
    public void submitTaxReturn(TaxInfo taxInfoToSubmit) {
        if(taxInfoToSubmit == null){
            view.showError("Tax information to delete is invalid or missing.");
        }
        try {
           boolean isSubmitted = tax.saveOneTaxInfo(taxInfoToSubmit);
            if(isSubmitted){
                view.showSuccess("Successfully saved tax information.");
                System.out.println("Successfully saved tax information.");
            }else{
                view.showError("Failed to save tax information");
            }
        } catch (Exception e) {
            view.showError("An error occurred while saving tax information: " + e.getMessage());
            //System.out.println("An error occurred while saving tax information: " + e.getMessage());
        }
    }

    /**
     * Deletes a specific tax record identified by the given TaxInfo object.
     * If the record is found, it is removed from storage.
     *
     * @param taxInfoToDelete the TaxInfo object representing the record to delete
     */
    @Override
    public void deleteTaxInfo(TaxInfo taxInfoToDelete) {
        if (taxInfoToDelete == null || taxInfoToDelete.getRecordId() == null) {
           // Nothing to delete if the TaxInfo object is null or recordId is missing
            view.showError("Tax information to delete is invalid or missing.");
        }

        try {
            // Retrieve the current list of TaxInfo records
            List<TaxInfo> currentTaxInfos = tax.getTaxInfoList();

            if (currentTaxInfos.isEmpty()) {
                // No records to delete if the list is empty
                view.showError("No tax records available to delete.");
            }

            // Filter out the TaxInfo to delete using the recordId (assuming recordId is unique)
            List<TaxInfo> updatedList = new ArrayList<>();
            for (TaxInfo taxInfo : currentTaxInfos) {
                if (taxInfo != null && taxInfo.getRecordId() != null && !taxInfoToDelete.getRecordId().equals(taxInfo.getRecordId())) {
                    updatedList.add(taxInfo);
                }
            }
            // If the size of the list hasn't changed, it means the record was not found
            if (updatedList.size() == currentTaxInfos.size()) {
                // No matching TaxInfo found to delete
                view.showError("Tax information with the given recordId not found.");
            }
            // Check if all records have been deleted
            if (updatedList.isEmpty()) {
                view.showSuccess("All tax records have been deleted.");
                return;
            }

            // Save the updated list back to the storage
            boolean isDeleted = tax.saveAllTaxInfo(updatedList);
            if(isDeleted){
                view.showSuccess("Tax information deleted successfully.");
            }else{
                view.showError("Failed to delete tax information.");
            }

        } catch (Exception e) {
            // Handle or log the exception
            view.showError("Error during tax info delete process: " + e.getMessage());

        }

    }


    /**
     * Loads TaxInfo records by taxpayer ID and year, and displays them in the View.
     *
     * @param taxPayerId the ID of the taxpayer
     * @param year the tax year
     */
    @Override
    public void loadTaxInfoByUserAndYear(String taxPayerId, String year) {
        List<TaxInfo> taxInfos = tax.getTaxInfoByUserAndYear(taxPayerId, year);
        if (view != null) {
            view.showFilteredTaxInfo(taxInfos);
        }
    }

    @Override
    public void updateTaxInfo(List<TaxInfo> taxInfoToUpdate) {
        if (view == null) return;
        if (taxInfoToUpdate == null || taxInfoToUpdate.isEmpty()) {
            view.showUpdateSuccess(); // Nothing to update, consider it success
            return;
        }

        try {

            boolean success = true;
            for(int i = 0; i < taxInfoToUpdate.size(); i++){
                if(!updateSingleTaxInfo(taxInfoToUpdate.get(i))){
                    success = false;
                    break; // Stop updating if any single update fails
                }
            }
            if (success) {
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
     * Returns a filtered list of passports based on the search query.
     * Uses the search presenter to perform the actual search.
     *
     * @param query The search query string
     * @return A filtered list of passports matching the query
     */
    @Override
    public List<TaxInfo> getFilteredTaxInfos(String query,List<TaxInfo> taxInfoList) {
        Log.d("DEBUG", "cached tax info list = "+taxInfoList.size());
        if (taxInfoList == null || taxInfoList.isEmpty()) {
            return Collections.emptyList(); // Return empty list if no passports are cached
        }

        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(taxInfoList);

        }

        try {

            return searchPresenter.performSearch(query, taxInfoList);

        } catch (Exception e) {
            Log.e(TAG, "Error during search operation", e);
            return Collections.emptyList(); // Return empty list on error
        }
    }

    @Override
    public String getErrorResult() {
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
     * Updates an existing TaxInfo record with the provided data.
     *
     * @param taxInfoToUpdate the updated TaxInfo object
     */
    @Override
    public boolean updateSingleTaxInfo(TaxInfo taxInfoToUpdate) {
        // Validate input TaxInfo object and its record ID
        if (taxInfoToUpdate == null || taxInfoToUpdate.getRecordId() == null) {
            view.showError("Invalid TaxInfo object or missing record ID.");
            return false;
        }

        try {
            // Retrieve the current list of stored TaxInfo objects
            List<TaxInfo> currentTaxInfos = tax.getTaxInfoList();
            if (currentTaxInfos == null || currentTaxInfos.isEmpty()) {
                view.showError("No TaxInfo found in storage.");
                return true;
            }

            // Search for the existing TaxInfo entry to update
            TaxInfo existingTaxInfo = null;
            for (TaxInfo existing : currentTaxInfos) {
                if (existing != null && existing.getRecordId().equals(taxInfoToUpdate.getRecordId())) {
                    existingTaxInfo = existing;
                    break;
                }
            }

            // If no matching record is found, return false
            if (existingTaxInfo == null) {
                view.showError("TaxInfo with the given record ID not found.");
                List<TaxInfo> newList = new ArrayList<>(currentTaxInfos);
                newList.add(taxInfoToUpdate);
                cachedTaxInfos = newList;
                boolean success = tax.saveAllTaxInfo(newList);
                return success;
            }

            // Update all fields of the found TaxInfo record
            existingTaxInfo.setTaxPayerName(taxInfoToUpdate.getTaxPayerName());
            existingTaxInfo.setTaxPayerId(taxInfoToUpdate.getTaxPayerId());
            existingTaxInfo.setIncomeAmount(taxInfoToUpdate.getIncomeAmount());
            existingTaxInfo.setDeductionAmount(taxInfoToUpdate.getDeductionAmount());
            existingTaxInfo.setAttachedFile(taxInfoToUpdate.getAttachedFile());
            existingTaxInfo.setYear(taxInfoToUpdate.getYear());

            // Save the updated list back to storage
            boolean isSaved = tax.saveAllTaxInfo(currentTaxInfos);
            if(isSaved){
                cachedTaxInfos = currentTaxInfos;
                view.showSuccess("TaxInfo updated successfully.");
                return true;
            }else{
                view.showError("Failed to update TaxInfo.");
                return false;
            }

        } catch (Exception e) {
            view.showError("Error during updating TaxInfo: " + e.getMessage());
        }
        return false;
    }

    /**
     * Uploads a file to the object storage system and associates it with an existing TaxInfo record.
     *
     * This method uploads the given input stream as a file, generates a UUID for the stored file,
     * finds the corresponding TaxInfo entry by its recordId, and updates the entry with the new file reference.
     *
     * @param recordId   The UUID of the TaxInfo record to associate the uploaded file with
     * @param inputStream The InputStream representing the file content to be uploaded
     * @param fileName   The original name of the file
     * @param fileSize   The size of the file in bytes
     * @throws IOException              If an I/O error occurs during file upload
     * @throws IllegalArgumentException If input parameters are invalid or the TaxInfo record is not found
     */
    @Override
    public void uploadFile(UUID recordId, InputStream inputStream, String fileName, long fileSize) throws IOException {
        UUID fileUuid = tax.uploadFileToDB(inputStream, fileName, fileSize);
        TaxInfo toUpdateTaxInfo = tax.findTaxInfoByRecordId(recordId);
        // Update fileUuid to a new taxInfo
        if (toUpdateTaxInfo == null) {
            throw new IllegalArgumentException("No TaxInfo found for recordId: " + recordId);
        }

        TaxInfo updatedTaxInfo = new TaxInfo(
                toUpdateTaxInfo.getRecordId(),
                toUpdateTaxInfo.getTaxPayerName(),
                toUpdateTaxInfo.getTaxPayerId(),
                toUpdateTaxInfo.getIncomeAmount(),
                toUpdateTaxInfo.getDeductionAmount(),
                fileUuid,
                toUpdateTaxInfo.getYear()
        );
        updateSingleTaxInfo(updatedTaxInfo);
    }

    @Override
    public InputStream downloadFile(UUID fileUuid) throws IOException {
        if (fileUuid == null) {
            throw new IllegalArgumentException("File UUID cannot be null");
        }

        //Create a storage request to download the file by its UUID
        StorageRequest<Void> request = new StorageRequest.Builder<Void>()
                .operationType(OperationType.READ)
                .storageType(StorageType.UNSTRUCTURED)
                .uuid(fileUuid)
                .data(null)
                .fileInfo(null)
                .build();

        StorageResponse<InputStream> response = storageContract.executeRequest(request);

        // Check if the response is successful
        if (!response.isSuccess()) {
            throw new IOException("File download failed: " + response.getMessage());
        }

        // Return the InputStream containing the file content
        return response.getData();
    }



    /**
     * Detaches the view from the presenter to prevent memory leaks.
     */
    @Override
    public void detachView() {
        // Detach the view to prevent memory leaks when the UI component is destroyed
        this.view = null;
    }

/*    @Override
    public void loadFillingHistory(String taxPayerId) {
        // Check if the taxPayerId is valid
        if (taxPayerId == null || taxPayerId.trim().isEmpty()) {
            view.showError("Taxpayer ID cannot be null or empty.");
            return;
        }

        try {
            // Retrieve the filing history records for the given taxPayerId
            List<TaxRecord> records = search.findAllRecordByPayerId(taxPayerId);

            // If records are found, show them in the view
            if (records != null && !records.isEmpty()) {
                view.showFillingHistory(records);  // Pass records to the view
            } else {
                // If no records found, show a message
                view.showError("No filing history found for the given Taxpayer ID.");
            }
        } catch (Exception e) {
            // Handle any exceptions that occur during the fetch operation
            view.showError("An error occurred while loading filing history: " + e.getMessage());
        }
    }

    @Override
    public void loadIncomeForm(String taxPayerId, Year year) {
        if (taxPayerId == null || year == null) {
            view.showError("TaxPayerId and Year cannot be null");
            return;
        }

        List<Income> incomes = search.findIncomesByYear(taxPayerId,year);

        if (incomes != null && !incomes.isEmpty()) {
            // Display the income form with the extracted income data
            view.showIncomeForm(incomes);
        } else {
            view.showError("No income records found for the given year");
        }
    }

    @Override
    public void loadDeductionForm(String taxPayerId, Year year) {
        // Check if the taxPayerId and year are valid (not null)
        if (taxPayerId == null || year == null) {
            view.showError("TaxPayerId and Year cannot be null");
            return;
        }

        // Retrieve the list of deductions for the given taxPayerId and year
        List<Deduction> deductions = search.findDeductionsByYear(taxPayerId, year);

        // If no deductions were found, show an empty deduction form or an error message
        if (deductions.isEmpty()) {
            view.showError("No deductions found for the given year.");
        } else {
            // Pass the deductions list to the view to display the deduction form
            view.showDeductionForm(deductions);
        }
    }

    @Override
    public void generatePreview(String taxPayerId, Year year) {
        TaxRecord record = search.findSelectedRecord(taxPayerId,year);
        // Check if the record exists
        if (record == null) {
            view.showError("No tax record found for this taxpayer in the specified year.");
            return;
        }

        // Check if the status is DRAFT
        if (record.getStatus() != TaxStatus.DRAFT) {
            // If the status is not DRAFT, show an error message to the user
            view.showError("Tax record is not in DRAFT status. Cannot generate preview.");
        }else{
            // Generate the preview based on the tax record
            // Calculate total income, deductions, taxable income, and tax owed
            double totalIncome = record.calculateTotalIncome();
            double totalDeduction = record.calculateTotalDeduction();
            double taxableIncome = totalIncome - totalDeduction;
            double taxOwed = record.getTaxOwed();

            // Create the preview object (assuming you have a TaxPreview class to hold this information)
            TaxPreview preview = new TaxPreview(
                    record.getTaxPayerId(),
                    record.getTaxYear(),
                    totalIncome,
                    totalDeduction,
                    taxableIncome,
                    taxOwed
            );
            view.showPreview(preview);
        }
    }*/


}
