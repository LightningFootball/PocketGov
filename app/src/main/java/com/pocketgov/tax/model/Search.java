package com.pocketgov.tax.model;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.authentication.model.User;
import com.pocketgov.passport.model.PassportInfo;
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
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class Search {
    private List<TaxRecord> taxRecords = new ArrayList<>();
    // Define a fixed UUID for the list of passports.
    private static final UUID TAXRECORD_LIST_UUID = IdGenerator.generateNameBasedUuid("user_taxRecord_collection");
    private static final Type TAXRECORD_LIST_TYPE = new TypeToken<List<TaxRecord>>() {}.getType();
    private final StorageContract storageContract;

    public Search(StorageContract storageContract) {
        this.storageContract = storageContract;
    }

    private List<TaxRecord> loadRecordsFromStorage() {
        StorageRequest<List<PassportInfo>> request = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(TAXRECORD_LIST_UUID)
                .classType(TAXRECORD_LIST_TYPE)
                .build();

        try {
            StorageResponse<List<TaxRecord>> response = storageContract.executeRequest(request);
            if (response.isSuccess() && response.getData() != null) {
                return response.getData();
            } else {
                // If the data doesn't exist, return an empty list
                return Collections.emptyList();
            }
        } catch (Exception e) {
            // Consider logging the exception here if needed for debugging, but requirements state no logging.
            throw new RuntimeException("Failed to retrieve tax record list", e);
        }
    }
    public List<TaxRecord> findAllRecordByPayerId(String taxPayerId) {
        // Check for null or empty taxPayerId
        if (taxPayerId == null || taxPayerId.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // Create an empty list to store the matching tax records
        List<TaxRecord> records = new ArrayList<>();

        // Iterate through all the tax records
        for (TaxRecord record : taxRecords) {
            // Check if the tax record's taxPayerId matches the given taxPayerId
            if (taxPayerId.equals(record.getTaxPayerId())) {
                // If they match, add the record to the results list
                records.add(record);
            }
        }
        // Return the result wrapped in an Optional using if-else
        if (records.isEmpty()) {
            return null;
        } else {
            return records;
        }
    }
    public List<Income> findIncomesByYear(String taxPayerId, Year year){
        List<TaxRecord> selectedRecords= findAllRecordByPayerId(taxPayerId);
        // If no records were found, return an empty list
        if (selectedRecords == null || selectedRecords.isEmpty()) {
            return Collections.emptyList();
        }

        // Create a list to store the filtered incomes
        List<Income> incomes = new ArrayList<>();

        // Iterate through each tax record
        for (TaxRecord record : selectedRecords) {
            // Check if the record's tax year matches the provided year
            if (record.getTaxYear().equals(year)) {
                // If it matches, add all the incomes from this record to the incomes list
                incomes.addAll(record.getIncomes());
            }
        }
        // Return the list of incomes
        return incomes;
    }
    public List<Deduction> findDeductionsByYear(String taxPayerId, Year year){
        // Retrieve the list of tax records for the given taxpayer ID
        List<TaxRecord> selectedRecords = findAllRecordByPayerId(taxPayerId);

        // If no records were found, return an empty list
        if (selectedRecords == null || selectedRecords.isEmpty()) {
            return Collections.emptyList();
        }

        // Create a list to store the filtered deductions
        List<Deduction> deductions = new ArrayList<>();

        // Iterate through each tax record
        for (TaxRecord record : selectedRecords) {
            // Check if the record's tax year matches the provided year
            if (record.getTaxYear().equals(year)) {
                // If it matches, add all the deductions from this record to the deductions list
                deductions.addAll(record.getDeductions());
            }
        }

        // Return the list of deductions
        return deductions;
    }
    public TaxRecord findSelectedRecord(String taxPayerId, Year year) {
        // Find the matching record by filtering based on taxPayerId and taxYear
        for (TaxRecord record : taxRecords) {
            // Check if both the taxPayerId and taxYear match the given inputs
            if (taxPayerId.equals(record.getTaxPayerId()) && year.equals(record.getTaxYear())) {
                // Return the first matching record
                return record;
            }
        }
        // If no matching record is found, return null
        return null;
    }

}
