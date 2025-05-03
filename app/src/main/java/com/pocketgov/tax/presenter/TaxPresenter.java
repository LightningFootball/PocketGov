package com.pocketgov.tax.presenter;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.tax.util.TaxContract;
import com.pocketgov.util.IdGenerator;

import java.io.File;
import java.lang.reflect.Type;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * TaxPresenter is the implementation of the TaxContract.Presenter interface,
 * responsible for managing the flow of tax-related information between the view (UI)
 * and the underlying storage. It handles actions such as submitting tax returns,
 * deleting tax records, updating tax information, and retrieving stored tax records.
 */
public class TaxPresenter implements TaxContract.Presenter {


    private final StorageContract storageContract;
    private static final UUID TAX_INFO_UUID = IdGenerator.generateNameBasedUuid("user_tax_info_collection");
    private static final Type TAX_LIST_TYPE = new TypeToken<List<TaxInfo>>() {}.getType();

    private TaxContract.View view; // View can be detached

    /**
     * Constructs a new TaxPresenter with the given StorageContract dependency.
     *
     * @param storageContract the StorageContract used for storage operations
     */
    public TaxPresenter(StorageContract storageContract) {
        this.storageContract = storageContract;
    }


    /**
     * Submits a new tax return by saving the provided TaxInfo to the storage.
     *
     * @param taxInfoToSubmit the TaxInfo object containing the tax return data
     */
    @Override
    public void submitTaxReturn(TaxInfo taxInfoToSubmit) {

        StorageRequest<TaxInfo> request = new StorageRequest.Builder<TaxInfo>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(TAX_INFO_UUID)
                .data(taxInfoToSubmit)
                .build();

        try {
            StorageResponse<TaxInfo> response = storageContract.executeRequest(request);
            if(response.isSuccess()){
                view.showSuccess("Successfully saved tax information.");
            }else{
                view.showError("Failed to save tax information: " + response.getMessage());
            }
        } catch (Exception e) {
            view.showError("An error occurred while saving tax information: " + e.getMessage());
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
            List<TaxInfo> currentTaxInfos = getAllTaxInfos();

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
            boolean isDeleted = saveAllTaxInfo(updatedList);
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
     * Loads all stored TaxInfo records and passes them to the View for display.
     */
    @Override
    public void loadAllTaxInfos() {
        List<TaxInfo> allTaxInfoList = getAllTaxInfos();
        if (view != null) {
            view.showAllTaxInfo(allTaxInfoList);
        }
    }



    /**
     * Retrieves all the stored TaxInfo records from the storage.
     *
     * @return a list of all stored TaxInfo objects, or an empty list if no records are found
     */
    public List<TaxInfo> getAllTaxInfos() {
        StorageRequest<List<TaxInfo>> request = new StorageRequest.Builder<List<TaxInfo>>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(TAX_INFO_UUID)
                .classType(TAX_LIST_TYPE)
                .build();

        try {
            StorageResponse<List<TaxInfo>> response = storageContract.executeRequest(request);

            // Ensure response is not null and contains valid data
            if (response != null && response.isSuccess() && response.getData() != null) {
                return response.getData();
            } else {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            // Optionally log the exception if allowed
            throw new RuntimeException("Failed to retrieve tax record list", e);
        }
    }


    /**
     * Saves the provided list of TaxInfo records to the storage.
     *
     * @param taxInfos the list of TaxInfo objects to save
     * @return true if the operation was successful, false otherwise
     */
    public boolean saveAllTaxInfo(List<TaxInfo> taxInfos) {
        StorageRequest<List<TaxInfo>> request = new StorageRequest.Builder<List<TaxInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(TAX_INFO_UUID)
                .data(taxInfos)
                .build();

        try {
            StorageResponse<List<TaxInfo>> response = storageContract.executeRequest(request);
            return response.isSuccess();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save tax info", e);
        }
    }

    /**
     * Loads TaxInfo records by taxpayer ID and year, and displays them in the View.
     *
     * @param taxPayerId the ID of the taxpayer
     * @param year the tax year
     */
    @Override
    public void loadTaxInfoByUserAndYear(String taxPayerId, Year year) {
        List<TaxInfo> taxInfos = getTaxInfoByUserAndYear(taxPayerId, year);
        if (view != null) {
            view.showFilteredTaxInfo(taxInfos);
        }
    }

    /**
     * Retrieves a list of TaxInfo records filtered by the given taxpayer ID and year.
     *
     * @param taxPayerId the ID of the taxpayer to filter by
     * @param year the tax year to filter by
     * @return a list of TaxInfo objects matching the criteria, or an empty list if no records are found
     */
    public List<TaxInfo> getTaxInfoByUserAndYear(String taxPayerId, Year year) {
        try {
            // Get all TaxInfo list
            List<TaxInfo> allTaxInfos = getAllTaxInfos();

            if (allTaxInfos == null || allTaxInfos.isEmpty()) {
                return Collections.emptyList();
            }

            // Filter selected TaxInfo by taxPayerId and year
            List<TaxInfo> filteredTaxInfos = allTaxInfos.stream()
                    .filter(taxInfo -> taxInfo != null && taxInfo.getTaxPayerId() != null
                            && taxInfo.getTaxPayerId().equals(taxPayerId) && taxInfo.getYear() == year)
                    .collect(Collectors.toList());

            return filteredTaxInfos;
        } catch (Exception e) {
            System.err.println("Error while retrieving tax info: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Updates an existing TaxInfo record with the provided data.
     *
     * @param taxInfoToUpdate the updated TaxInfo object
     */
    @Override
    public void updateTaxInfo(TaxInfo taxInfoToUpdate) {
        // Validate input TaxInfo object and its record ID
        if (taxInfoToUpdate == null || taxInfoToUpdate.getRecordId() == null) {
            view.showError("Invalid TaxInfo object or missing record ID.");
        }

        try {
            // Retrieve the current list of stored TaxInfo objects
            List<TaxInfo> currentTaxInfos = getAllTaxInfos();
            if (currentTaxInfos == null || currentTaxInfos.isEmpty()) {
                view.showError("No TaxInfo found in storage.");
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
            }

            // Update all fields of the found TaxInfo record
            existingTaxInfo.setTaxPayerName(taxInfoToUpdate.getTaxPayerName());
            existingTaxInfo.setTaxPayerId(taxInfoToUpdate.getTaxPayerId());
            existingTaxInfo.setIncomeAmount(taxInfoToUpdate.getIncomeAmount());
            existingTaxInfo.setDeductionAmount(taxInfoToUpdate.getDeductionAmount());
            existingTaxInfo.setAttachedFile(taxInfoToUpdate.getAttachedFile());
            existingTaxInfo.setYear(taxInfoToUpdate.getYear());

            // Save the updated list back to storage
            boolean isSaved = saveAllTaxInfo(currentTaxInfos);
            if(isSaved){
                view.showSuccess("TaxInfo updated successfully.");
            }else{
                view.showError("Failed to update TaxInfo.");
            }

        } catch (Exception e) {
            view.showError("Error during updating TaxInfo: " + e.getMessage());
        }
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
