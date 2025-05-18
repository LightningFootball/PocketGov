package com.pocketgov.authentication.model;

import android.util.Log;

import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.util.IdGenerator;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

import java.io.InputStream;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Represents a user in the system.
 * Contains user profile information and associated credentials for authentication.
 * The personalIdentityNumber is treated as the primary identifier and is generally immutable after creation.
 *
 * @author Zerun Li @u8014096
 * @author Ying Chang @u7905019
 */
@Root(name = "user")
public class User implements Serializable {
/**
     * Personal identity number (ID card number) used as a unique identifier across systems.
     */
    @Element(name = "personalIdentityNumber")
    private String personalIdentityNumber;

    /**
     * The username for the user. Also stored within the Credentials object.
     */
    @Element(name = "username")
    private String username;

    /**
     * The user's credentials, containing the username and hashed password.
     */
    @Element(name = "credentials")
    private Credential credentials;

    /**
     * User's nickname.
     */
    @Element(name = "nickname", required = false)
    private String nickname;
    
    /**
     * UUID for the user's profile photo.
     */
    @Element(name = "photoUuid", required = false)
    private UUID photoUuid;

    /**
     * The identity of the user (e.g., government employee, citizen).
     */
    @Element(name = "userIdentity")
    private UserIdentity userIdentity;
    
    /**
     * User's first name.
     */
    @Element(name = "firstName", required = false)
    private String firstName;
    
    /**
     * User's last name.
     */
    @Element(name = "lastName", required = false)
    private String lastName;

    /**
     * Default constructor.
     * Required by some frameworks for instantiation (e.g., ORM, JSON deserialization).
     */
    public User() {
        // Used by frameworks or for manual object creation followed by setters.
    }

    /**
     * Constructs a new User with the given details.
     * The username is derived from the provided Credentials object.
     *
     * @param personalIdentityNumber The user's personal identity number. Must not be null.
     * @param credentials  The user's credentials (containing username and hashed password). Must not be null.
     * @param nickname     The user's nickname.
     * @param photoUuid    The UUID of the user's photo.
     * @param userIdentity The identity of the user.
     * @param firstName    The user's first name.
     * @param lastName     The user's last name.
     * @throws NullPointerException if credentials is null.
     */
    public User(String personalIdentityNumber, Credential credentials, String nickname,  UUID photoUuid, 
                UserIdentity userIdentity, String firstName, String lastName) {
        Objects.requireNonNull(personalIdentityNumber, "Personal identity number cannot be null");
        Objects.requireNonNull(credentials, "Credentials cannot be null");
        this.personalIdentityNumber = personalIdentityNumber;
        this.username = credentials.getUsername(); // Get username from Credentials
        this.credentials = credentials;
        this.nickname = nickname;
        this.photoUuid = photoUuid;
        this.userIdentity = userIdentity;
        this.firstName = firstName;
        this.lastName = lastName;
    }
    
    /**
     * Gets the user's username.
     *
     * @return The username.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username.
     * For use by serialization/deserialization frameworks only. External applications should not call this method directly.
     *
     * @param username The username to set.
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the user's credentials object.
     *
     * @return The Credentials object containing the username and hashed password.
     */
    public Credential getCredentials() {
        return credentials;
    }

    /**
     * Sets the user's credentials.
     * For use by serialization/deserialization frameworks only. External applications should not call this method directly.
     *
     * @param credentials The credentials to set.
     */
    public void setCredentials(Credential credentials) {
        this.credentials = credentials;
        this.username= credentials.getUsername(); // Update username if credentials change
    }

    /**
     * Gets the user's nickname.
     *
     * @return The nickname.
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Sets the user's nickname.
     *
     * @param nickname The new nickname.
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     * Gets the UUID of the user's photo.
     *
     * @return The photo UUID.
     */
    public UUID getPhotoUuid() {
        return photoUuid;
    }

    /**
     * Sets the UUID of the user's photo.
     *
     * @param photoUuid The new photo UUID.
     */
    public void setPhotoUuid(UUID photoUuid) {
        this.photoUuid = photoUuid;
    }

    /**
     * Gets the user's identity.
     *
     * @return The UserIdentity enum value.
     */
    public UserIdentity getUserIdentity() {
        return userIdentity;
    }

    /**
     * Sets the user's identity.
     *
     * @param userIdentity The identity to set.
     */
    public void setUserIdentity(UserIdentity userIdentity) {
        this.userIdentity = userIdentity;
    }

    /**
     * Updates the user's credentials with a new password.
     * This creates a new Credentials object with the same username but a newly hashed password,
     * replacing the old one.
     *
     * @param newPlainTextPassword The new plain text password. Must not be null or empty.
     * @throws NullPointerException     if newPlainTextPassword is null.
     * @throws IllegalArgumentException if newPlainTextPassword is empty.
     */
    public void updatePassword(String newPlainTextPassword) {
        // Create a new Credentials object using the existing username and the new plain text password.
        // createWithPlainTextPassword handles null and empty password checks.
        Credential newCredentials = Credential.createWithPlainTextPassword(this.username, newPlainTextPassword);
        this.credentials = newCredentials;
    }

    /**
     * Gets the user's first name.
     *
     * @return The first name.
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the user's first name.
     *
     * @param firstName The first name to set.
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gets the user's last name.
     *
     * @return The last name.
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the user's last name.
     *
     * @param lastName The last name to set.
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gets the user's personal identity number.
     *
     * @return The personal identity number.
     */
    public String getPersonalIdentityNumber() {
        return personalIdentityNumber;
    }

    /**
     * Sets the user's personal identity number.
     *
     * @param personalIdentityNumber The personal identity number to set.
     */
    public void setPersonalIdentityNumber(String personalIdentityNumber) {
        Objects.requireNonNull(personalIdentityNumber, "Personal identity number cannot be null");
        if (personalIdentityNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Personal identity number cannot be empty or whitespace");
        }
        this.personalIdentityNumber = personalIdentityNumber;
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * Equality is primarily based on the personalIdentityNumber, as it's the unique identifier across systems.
     *
     * @param o The reference object with which to compare.
     * @return true if this object is the same as the obj argument; false otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(personalIdentityNumber, user.personalIdentityNumber);
    }

    /**
     * Returns a hash code value for the object.
     * Primarily based on the personalIdentityNumber to be consistent with the equals() method.
     *
     * @return A hash code value for this object.
     */
    @Override
    public int hashCode() {
        // Generate hash code primarily based on personalIdentityNumber
        return Objects.hash(personalIdentityNumber);
    }

    /**
     * Returns a string representation of the user object.
     *
     * @return A string representation of the object.
     */
    @Override
    public String toString() {
        // Note: Credentials' toString hides the hash for security.
        return "User{" +
                "username='" + username + '\'' +
                ", credentials=" + credentials +
                ", nickname='" + nickname + '\'' +
                ", photoUuid=" + photoUuid +
                ", userIdentity=" + userIdentity +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", personalIdentityNumber='" + personalIdentityNumber + '\'' +
                '}';
    }

    /**
     * Retrieves the photo InputStream for this user.
     *
     * @param storageContract The storage contract implementation to use for data loading.
     * @return An Optional containing the InputStream of the photo if found and successfully retrieved,
     * otherwise an empty Optional.
     */
    public Optional<InputStream> getUserPhotoStream(StorageContract storageContract) {
        if (this.photoUuid == null) {
            Log.e("User", "User " + this.username + " does not have a photo UUID.");
            return Optional.empty();
        }

        StorageRequest<InputStream> readRequest = new StorageRequest.Builder<InputStream>()
                .operationType(OperationType.READ)
                .storageType(StorageType.UNSTRUCTURED)
                .uuid(IdGenerator.generateNameBasedUuid(this.username+"_avatar"))
                // No classType needed for UNSTRUCTURED READ
                .build();

        try {
            StorageResponse<InputStream> response = storageContract.executeRequest(readRequest);
            if (response.isSuccess() && response.getData() != null) {
                Log.d("User", "Successfully retrieved photo stream for user: " + this.username);
                // Note: The caller is responsible for closing the InputStream.
                return Optional.of(response.getData());
            } else {
                Log.e("User", "Failed to retrieve photo stream for user " + this.username + ": " + response.getMessage());
                return Optional.empty();
            }
        } catch (Exception e) {
            Log.e("User", "Exception occurred while retrieving photo stream for user " + this.username + " with UUID: " + this.photoUuid);
            e.printStackTrace();
            return Optional.empty();
        }
    }
}