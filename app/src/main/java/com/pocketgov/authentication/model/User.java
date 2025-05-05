package com.pocketgov.authentication.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a user in the system.
 * Contains user profile information and associated credentials for authentication.
 * The username is treated as the primary identifier and is generally immutable after creation.
 *
 * @author Ying Chang
 * @author Zerun Li
 */
public class User implements Serializable {
    /**
     * The unique username for the user. Also stored within the Credentials object.
     * Considered the primary identifier for equality checks.
     */
    private String username;

    /**
     * The user's credentials, containing the username and hashed password.
     */
    private Credential credentials;

    /**
     * User's nickname.
     */
    private String nickname;

    /**
     * URL for the user's profile photo.
     */
    private String photoUrl;

    /**
     * UUID for the user's profile photo.
     */
    private UUID photoUuid;

    /**
     * The identity of the user (e.g., government employee, citizen).
     */
    private UserIdentity userIdentity;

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
     * @param credentials The user's credentials (containing username and hashed password). Must not be null.
     * @param nickname    The user's nickname.
     * @param photoUrl    The URL of the user's photo.
     * @param photoUuid   The UUID of the user's photo.
     * @param userIdentity The identity of the user. Defaults to CITIZEN if null.
     * @throws NullPointerException if credentials is null.
     */
    public User(Credential credentials, String nickname, String photoUrl, UUID photoUuid, UserIdentity userIdentity) {
        Objects.requireNonNull(credentials, "Credentials cannot be null");
        this.username = credentials.getUsername(); // Get username from Credentials
        this.credentials = credentials;
        this.nickname = nickname;
        this.photoUrl = photoUrl;
        this.photoUuid = photoUuid;
        // Assign default identity if null is provided
        this.userIdentity = (userIdentity != null) ? userIdentity : UserIdentity.CITIZEN;
    }

    /**
     * Convenience constructor that defaults userIdentity to CITIZEN.
     *
     * @param credentials The user's credentials (containing username and hashed password). Must not be null.
     * @param nickname    The user's nickname.
     * @param photoUrl    The URL of the user's photo.
     * @param photoUuid   The UUID of the user's photo.
     */
     public User(Credential credentials, String nickname, String photoUrl, UUID photoUuid) {
        this(credentials, nickname, photoUrl, photoUuid, UserIdentity.CITIZEN); // Default to CITIZEN
     }

    /**
     * Gets the user's username.
     *
     * @return The username.
     */
    public String getUsername(){
        return username;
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
     * Gets the URL of the user's photo.
     *
     * @return The photo URL string.
     */
    public String getPhotoUrl() {
        return photoUrl;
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
     * Gets the user's identity.
     *
     * @return The UserIdentity enum value.
     */
    public UserIdentity getUserIdentity() {
        return userIdentity;
    }

    /**
     * Updates the user's credentials with a new password.
     * This creates a new Credentials object with the same username but a newly hashed password,
     * replacing the old one.
     *
     * @param newPlainTextPassword The new plain text password. Must not be null or empty.
     * @throws NullPointerException if newPlainTextPassword is null.
     * @throws IllegalArgumentException if newPlainTextPassword is empty.
     */
    public void updatePassword(String newPlainTextPassword) {
        // Create a new Credentials object using the existing username and the new plain text password.
        // createWithPlainTextPassword handles null and empty password checks.
        Credential newCredentials = Credential.createWithPlainTextPassword(this.username, newPlainTextPassword);
        this.credentials = newCredentials;
    }

    // No setUsername method is provided; username is treated as immutable or updated via specific services.

    /**
     * Indicates whether some other object is "equal to" this one.
     * Equality is primarily based on the username, as it's the unique identifier.
     *
     * @param o The reference object with which to compare.
     * @return true if this object is the same as the obj argument; false otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        // Primarily compare based on username, as it's the main identifier.
        // Other fields considered part of the core identity could also be included.
        return Objects.equals(username, user.username);
        // Alternatively, for stricter equality check:
        // return Objects.equals(username, user.username) &&
        //        Objects.equals(credentials, user.credentials) && // Comparing Credentials might involve comparing hashes
        //        Objects.equals(nickname, user.nickname) &&
        //        Objects.equals(photoUrl, user.photoUrl) &&
        //        Objects.equals(photoUuid, user.photoUuid);
    }

    /**
     * Returns a hash code value for the object.
     * Primarily based on the username to be consistent with the equals() method.
     *
     * @return A hash code value for this object.
     */
    @Override
    public int hashCode() {
        // Generate hash code primarily based on username.
        return Objects.hash(username);
        // Alternatively, if equals compares more fields:
        // return Objects.hash(username, credentials, nickname, photoUrl, photoUuid);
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
                ", photoUrl='" + photoUrl + '\'' +
                ", photoUuid=" + photoUuid +
                '}';
    }
}