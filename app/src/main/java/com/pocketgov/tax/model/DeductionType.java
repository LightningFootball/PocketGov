package com.pocketgov.tax.model;

/**
 * DeductionType Enumeration shows all types of deductions
 *
 * @author Ying Chang
 */
public enum DeductionType {
    MEDICAL_EXPENSES,     // Medical-related deductions
    EDUCATION_EXPENSES,   // Tuition, books, or other educational costs
    MORTGAGE_INTEREST,    // Interest paid on a home mortgage
    CHARITABLE_DONATIONS, // Donations to registered charities
    RETIREMENT_CONTRIBUTIONS, // Contributions to retirement or pension plans
    BUSINESS_EXPENSES,    // Work-related or business operation expenses
    CHILDCARE_EXPENSES,   // Costs related to child care
    OTHER                 // Any other deduction not listed above
}
