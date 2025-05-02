package com.pocketgov.tax.model;

/**
 * TaxStatus Enumeration shows all types of the tax status.
 *
 * @author Ying Chang
 */
public enum TaxStatus {
    DRAFT,        // The tax form is in draft state and has not been submitted yet
    SUBMITTED,    // The tax form has been submitted for review or processing
    APPROVED,     // The tax submission has been approved by the authority
    REJECTED,     // The tax submission was reviewed but rejected due to issues
    PENDING,      // The tax submission is pending review or further action
    UNDER_REVIEW, // The tax submission is currently under review
    COMPLETED     // The tax process is fully completed and finalized
}
