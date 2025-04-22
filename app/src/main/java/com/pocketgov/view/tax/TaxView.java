package com.pocketgov.view.tax;

//public class TaxView {
//}

public interface TaxView {
//    void showFilingHistory(List<TaxRecord> records);
//    void showIncomeForm(TaxFormIncome form);
//    void showDeductionForm(TaxFormDeduction form);
//    void showPreview(TaxPreview summary);
    void showSubmissionSuccess();
    void showError(String message);
}