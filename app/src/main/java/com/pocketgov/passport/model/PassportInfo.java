package com.pocketgov.passport.model;

import java.util.Objects;

/**
 * PassportInfo class represents the information of a passport.
 * This is a data model class that contains all the relevant passport details.
 *
 * @author Zerun Li @u8014096
 */
public class PassportInfo {
    private String personalIdentityNumber;
    private String firstName;
    private String lastName;
    private String passportNumber;
    private String nationality;
    private String dateOfBirth;
    private String issueDate;
    private String expiryDate;

    /**
     * Default constructor (required for some serialization frameworks like Jackson)
     */
    public PassportInfo() {
    }

    /**
     * Constructor with all passport information fields
     *
     * @param personalIdentityNumber The personal identity number linked to User
     * @param firstName      The first name of the passport holder
     * @param lastName       The last name of the passport holder
     * @param passportNumber The passport number (unique identifier)
     * @param nationality    The nationality of the passport holder
     * @param dateOfBirth    The date of birth of the passport holder
     * @param issueDate      The date when the passport was issued
     * @param expiryDate     The date when the passport expires
     */
    public PassportInfo(String personalIdentityNumber, String firstName, String lastName, String passportNumber, String nationality, String dateOfBirth, String issueDate, String expiryDate) {
        Objects.requireNonNull(personalIdentityNumber, "Personal identity number cannot be null");
        if (personalIdentityNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Personal identity number cannot be empty or whitespace");
        }
        this.personalIdentityNumber = personalIdentityNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.passportNumber = passportNumber;
        this.nationality = nationality;
        this.dateOfBirth = dateOfBirth;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
    }

    public String getPersonalIdentityNumber() {
        return personalIdentityNumber;
    }
    
    public void setPersonalIdentityNumber(String personalIdentityNumber) {
        Objects.requireNonNull(personalIdentityNumber, "Personal identity number cannot be null");
        if (personalIdentityNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Personal identity number cannot be empty or whitespace");
        }
        this.personalIdentityNumber = personalIdentityNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    /**
     * Checks if this passport is equal to another object.
     * Two passports are considered equal if they have the same personalIdentityNumber.
     *
     * @param o The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PassportInfo that = (PassportInfo) o;
        return Objects.equals(personalIdentityNumber, that.personalIdentityNumber);
    }

    /**
     * Generates a hash code for this passport based on the personalIdentityNumber.
     *
     * @return The hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(personalIdentityNumber);
    }

    /**
     * Returns a string representation of this passport with all its fields.
     *
     * @return A string representation of this passport
     */
    @Override
    public String toString() {
        return "PassportInfo{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", passportNumber='" + passportNumber + '\'' +
                ", nationality='" + nationality + '\'' +
                ", dateOfBirth='" + dateOfBirth + '\'' +
                ", issueDate='" + issueDate + '\'' +
                ", expiryDate='" + expiryDate + '\'' +
                ", personalIdentityNumber='" + personalIdentityNumber + '\'' +
                '}';
    }
}