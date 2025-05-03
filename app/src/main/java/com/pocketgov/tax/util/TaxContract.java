package com.pocketgov.tax.util;

import com.pocketgov.tax.model.Deduction;
import com.pocketgov.tax.model.Income;
import com.pocketgov.tax.model.TaxPreview;
import com.pocketgov.tax.model.TaxRecord;
import com.pocketgov.tax.model.TaxSummary;

import java.time.Year;
import java.util.List;

public interface TaxContract {

    interface View {
        void showTaxDashboard(List<TaxSummary> taxSummaries);
        void showDeductionForm(List<Deduction> deductions);
        void showIncomeForm(List<Income> incomes);
        void showFillingHistory(List<TaxRecord> records);
        void showPreview(TaxPreview taxRecord);
        void showSubmissionSuccess();
        void showError(String message);
    }

    interface Presenter {
        void loadFillingHistory(String taxPayerId);
        void loadIncomeForm(String taxPayerId, Year year);
        void loadDeductionForm(String taxPayerId, Year year);
        void generatePreview(String taxPayerId, Year year);
        void submitTaxReturn(String taxPayerId, Year year);
        void detachView();
    }
}
