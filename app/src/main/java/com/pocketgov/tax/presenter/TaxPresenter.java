package com.pocketgov.tax.presenter;

import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.tax.model.Deduction;
import com.pocketgov.tax.model.Income;
import com.pocketgov.tax.model.Search;
import com.pocketgov.tax.model.TaxPreview;
import com.pocketgov.tax.model.TaxRecord;
import com.pocketgov.tax.model.TaxStatus;
import com.pocketgov.tax.util.TaxContract;

import java.time.Year;
import java.util.List;

public class TaxPresenter implements TaxContract.Presenter {

    private final TaxRecord taxRecordModel;
    private final StorageContract storageContract;
    private final Search search;
    private TaxContract.View view; // View can be detached

    public TaxPresenter(TaxRecord taxRecordModel, StorageContract storageContract, Search search) {
        this.taxRecordModel = taxRecordModel;
        this.storageContract = storageContract;
        this.search = search;
    }

    @Override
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
    }

    @Override
    public void submitTaxReturn(String taxPayerId, Year year) {

    }

    @Override
    public void detachView() {

    }
}
