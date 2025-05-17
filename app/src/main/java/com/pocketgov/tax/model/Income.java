package com.pocketgov.tax.model;

import java.time.YearMonth;
import java.util.UUID;

/**
 * Income class represents the information of income per month.
 *
 * @author Ying Chang
 */
public class Income {
    private String taxPayerId;
    private IncomeType incomeType;        // Source of the income
    private YearMonth month;
    private double amount;        // Amount of income earned
    private String description;   // Optional description for the income
    private String documentReference;

    // Constructor
    public Income(String taxPayerId, IncomeType incomeType, YearMonth month, double amount,
                  String description, String documentReference) {
        this.taxPayerId = taxPayerId;
        this.incomeType = incomeType;
        this.month = month;
        this.amount = amount;
        this.description = description;
        this.documentReference = documentReference;
    }

    // Default constructor
    public Income() {
    }

    // Getters and Setters

    public String getTaxPayerId() {
        return taxPayerId;
    }

    public void setTaxPayerId(String taxPayerId) {
        this.taxPayerId = taxPayerId;
    }

    public IncomeType getIncomeType() {
        return incomeType;
    }

    public void setIncomeType(IncomeType incomeType) {
        this.incomeType = incomeType;
    }
    public YearMonth getMonth(){
        return month;
    }

    public void setMonth(YearMonth month){
        this.month = month;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDocumentReference() {
        return documentReference;
    }

    public void setDocumentReference(String documentReference) {
        this.documentReference = documentReference;
    }
}
