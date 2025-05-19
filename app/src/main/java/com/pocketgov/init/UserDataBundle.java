package com.pocketgov.init;

import com.pocketgov.authentication.model.UserIdentity;
import com.pocketgov.tax.model.TaxInfo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Data class for holding user information when creating or processing user data.
 * This class is used to bundle all data related to a user for initialization and data transfer.
 *
 * @author Zerun Li @u8014096
 */
public class UserDataBundle {
    private String email;
    private String password;
    private String nickname;
    private String firstName;
    private String lastName;
    private UserIdentity identity;
    private UUID photoUuid;
    private String personalIdentityNumber;
    private LocalDate birthDate;
    private String nationality;
    private List<TaxInfo> taxInfos;

    /**
     * Default constructor.
     */
    public UserDataBundle() {
        // Default constructor
        this.taxInfos = new ArrayList<>();
    }

    /**
     * Constructs a new UserDataBundle with all fields except taxInfos.
     *
     * @param email                 The user's email
     * @param password              The user's password
     * @param nickname              The user's nickname
     * @param firstName             The user's first name
     * @param lastName              The user's last name
     * @param identity              The user's identity type
     * @param photoUuid             The UUID of the user's photo
     * @param personalIdentityNumber The user's personal identity number
     * @param birthDate             The user's birth date
     * @param nationality           The user's nationality
     */
    public UserDataBundle(String email, String password, String nickname, String firstName, String lastName, UserIdentity identity, UUID photoUuid, String personalIdentityNumber, LocalDate birthDate, String nationality) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
        this.firstName = firstName;
        this.lastName = lastName;
        this.identity = identity;
        this.photoUuid = photoUuid;
        this.personalIdentityNumber = personalIdentityNumber;
        this.birthDate = birthDate;
        this.nationality = nationality;
        this.taxInfos = new ArrayList<>();
    }

    /**
     * Constructs a new UserDataBundle with all fields including taxInfos.
     *
     * @param email                 The user's email
     * @param password              The user's password
     * @param nickname              The user's nickname
     * @param firstName             The user's first name
     * @param lastName              The user's last name
     * @param identity              The user's identity type
     * @param photoUuid             The UUID of the user's photo
     * @param personalIdentityNumber The user's personal identity number
     * @param birthDate             The user's birth date
     * @param nationality           The user's nationality
     * @param taxInfos              The list of user's tax information
     */
    public UserDataBundle(String email, String password, String nickname, String firstName, String lastName, UserIdentity identity, UUID photoUuid, String personalIdentityNumber, LocalDate birthDate, String nationality, List<TaxInfo> taxInfos) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
        this.firstName = firstName;
        this.lastName = lastName;
        this.identity = identity;
        this.photoUuid = photoUuid;
        this.personalIdentityNumber = personalIdentityNumber;
        this.birthDate = birthDate;
        this.nationality = nationality;
        this.taxInfos = taxInfos != null ? taxInfos : new ArrayList<>();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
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

    public UserIdentity getIdentity() {
        return identity;
    }

    public void setIdentity(UserIdentity identity) {
        this.identity = identity;
    }

    public UUID getPhotoUuid() {
        return photoUuid;
    }

    public void setPhotoUuid(UUID photoUuid) {
        this.photoUuid = photoUuid;
    }

    public String getPersonalIdentityNumber() {
        return personalIdentityNumber;
    }

    public void setPersonalIdentityNumber(String personalIdentityNumber) {
        this.personalIdentityNumber = personalIdentityNumber;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public List<TaxInfo> getTaxInfos() {
        return taxInfos;
    }

    public void setTaxInfos(List<TaxInfo> taxInfos) {
        this.taxInfos = taxInfos != null ? taxInfos : new ArrayList<>();
    }

    /**
     * Adds a TaxInfo object to the user's tax information list.
     *
     * @param taxInfo The tax information to add
     */
    public void addTaxInfo(TaxInfo taxInfo) {
        if (taxInfo != null) {
            if (this.taxInfos == null) {
                this.taxInfos = new ArrayList<>();
            }
            this.taxInfos.add(taxInfo);
        }
    }
}
