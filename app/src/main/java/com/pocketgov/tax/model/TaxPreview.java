package com.pocketgov.tax.model;

import java.time.Year;

public class TaxPreview {
    private String taxPayerId;
    private Year taxYear;
    private double totalIncome;
    private double totalDeduction;
    private double taxableIncome;
    private double taxOwed;

    // Constructor to initialize all the fields
    public TaxPreview(String taxPayerId, Year taxYear, double totalIncome,
                      double totalDeduction, double taxableIncome, double taxOwed) {
        this.taxPayerId = taxPayerId;
        this.taxYear = taxYear;
        this.totalIncome = totalIncome;
        this.totalDeduction = totalDeduction;
        this.taxableIncome = taxableIncome;
        this.taxOwed = taxOwed;
    }

    // Getters and Setters for each field

    public String getTaxPayerId() {
        return taxPayerId;
    }

    public void setTaxPayerId(String taxPayerId) {
        this.taxPayerId = taxPayerId;
    }

    public Year getTaxYear() {
        return taxYear;
    }

    public void setTaxYear(Year taxYear) {
        this.taxYear = taxYear;
    }

    public double getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(double totalIncome) {
        this.totalIncome = totalIncome;
    }

    public double getTotalDeduction() {
        return totalDeduction;
    }

    public void setTotalDeductions(double totalDeduction) {
        this.totalDeduction = totalDeduction;
    }

    public double getTaxableIncome() {
        return taxableIncome;
    }

    public void setTaxableIncome(double taxableIncome) {
        this.taxableIncome = taxableIncome;
    }

    public double getTaxOwed() {
        return taxOwed;
    }

    public void setTaxOwed(double taxOwed) {
        this.taxOwed = taxOwed;
    }
}
