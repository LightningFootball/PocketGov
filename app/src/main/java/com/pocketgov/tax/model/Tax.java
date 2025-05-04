package com.pocketgov.tax.model;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.util.IdGenerator;

import java.lang.reflect.Type;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class Tax {
    private List<TaxInfo> taxInfoList = new ArrayList<>();
    private final StorageContract storageContract;
    private static final UUID TAX_INFO_UUID = IdGenerator.generateNameBasedUuid("user_tax_info_collection");
    private static final Type TAX_LIST_TYPE = new TypeToken<List<TaxInfo>>() {}.getType();


    public Tax(StorageContract storageContract) {
        this.storageContract = storageContract;
    }
    public void initialize() {
        readAllTaxInfos();
    }
    public List<TaxInfo> getTaxInfoList(){
        return this.taxInfoList;
    }


    /**
     * Retrieves all the stored TaxInfo records from the storage.
     */
    public void readAllTaxInfos() {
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
                this.taxInfoList = new ArrayList<>(response.getData());
            } else {
                this.taxInfoList = new ArrayList<>(Collections.emptyList());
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
     * Saves the provided list of TaxInfo records to the storage.
     *
     * @param taxInfo one TaxInf objects to save
     * @return true if the operation was successful, false otherwise
     */
    public boolean saveOneTaxInfo(TaxInfo taxInfo) {
        StorageRequest<TaxInfo> request = new StorageRequest.Builder<TaxInfo>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(TAX_INFO_UUID)
                .data(taxInfo)
                .build();

        try {
            StorageResponse<TaxInfo> response = storageContract.executeRequest(request);
            return response.isSuccess();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save tax info", e);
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
            List<TaxInfo> allTaxInfos = getTaxInfoList();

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
     * Finds and returns the TaxInfo object associated with the given recordId.
     * If no matching TaxInfo object is found, an IllegalArgumentException is thrown.
     *
     * This method iterates through the list of TaxInfo objects and compares each object's
     * recordId to the provided UUID. Once a match is found, the corresponding TaxInfo object
     * is returned. If no match is found after iterating through the entire list, an exception
     * is thrown to signal the absence of the requested TaxInfo.
     *
     * @param recordId The UUID of the record to search for.
     * @return The TaxInfo object associated with the provided recordId.
     * @throws IllegalArgumentException If no TaxInfo is found for the given recordId.
     */
    public TaxInfo findTaxInfoByRecordId(UUID recordId){
        List<TaxInfo> taxInfoList = getTaxInfoList();

        for (TaxInfo info : taxInfoList) {
            if (info.getRecordId().equals(recordId)) {
                return info;
            }
        }
        throw new IllegalArgumentException("No TaxInfo found for recordId: " + recordId);
    }

}
