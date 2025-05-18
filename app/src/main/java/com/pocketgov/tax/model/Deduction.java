package com.pocketgov.tax.model;

import java.time.Year;

/**
 * Deduction class represents the information of deductions of the payer per year
 *
 * @author Ying Chang
 */
public class Deduction {
    private String taxPayerId;
    // The type of deduction
    private DeductionType deductionType;

    // The amount of money claimed as a deduction
    private double amount;

    // A brief description or explanation of the deduction, such as the reason for claiming it
    private String description;

    // The year when the deduction is applicable
    private Year applicableYear;

    // Indicates whether the deduction has been claimed in the tax filing
    private boolean isClaimed;

    // A reference to any relevant document or receipt, such as an invoice number or reference code
    private String documentReference;

    // Constructor to initialize the Deduction object with all attributes
    public Deduction(String taxPayerId,DeductionType deductionType, double amount, String description,
                     Year applicableYear, boolean isClaimed, String documentReference) {
        this.taxPayerId = taxPayerId;
        this.deductionType = deductionType;
        this.amount = amount;
        this.description = description;
        this.applicableYear = applicableYear;
        this.isClaimed = isClaimed;
        this.documentReference = documentReference;
    }

    // Getter and Setter methods for each attribute

    public String getTaxPayerId() {
        return taxPayerId;
    }

    public void setTaxPayerId(String taxPayerId) {
        this.taxPayerId = taxPayerId;
    }
    public DeductionType getDeductionType() {
        return deductionType;
    }

    public void setDeductionType(DeductionType deductionType) {
        this.deductionType = deductionType;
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

    public Year getApplicableYear() {
        return applicableYear;
    }

    public void setApplicableYear(Year applicableYear) {
        this.applicableYear = applicableYear;
    }

    public boolean isClaimed() {
        return isClaimed;
    }

    public void setClaimed(boolean claimed) {
        isClaimed = claimed;
    }

    public String getDocumentReference() {
        return documentReference;
    }

    public void setDocumentReference(String documentReference) {
        this.documentReference = documentReference;
    }

}
