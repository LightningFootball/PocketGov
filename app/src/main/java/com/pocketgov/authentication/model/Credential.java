package com.pocketgov.authentication.model;

import com.pocketgov.authentication.utils.PasswordUtil;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents user credential (username and hashed password).
 * This class is immutable. Use the static factory method to create instances.
 *
 * @author Zerun Li @u8014096
 */
@Root(name = "credential")
public class Credential implements Serializable {

    // Fields are no longer final to support SimpleXML serialization
    @Element(name = "username", required = true)
    private String username;

    // Stores the HASHED password
    @Element(name = "hashedPassword", required = true)
    private String hashedPassword;

    /**
     * Empty constructor for SimpleXML use.
     * Note: Do not use this constructor directly! Use createWithPlainTextPassword method instead.
     */
    public Credential() {
        // For SimpleXML use only - Initialize to null instead of empty strings to properly trigger NullPointerException in tests
        this.username = null;
        this.hashedPassword = null;
    }

    // Private constructor taking the final state (hashed password)
    private Credential(String username, String hashedPassword) {
        this.username = Objects.requireNonNull(username, "Username cannot be null");
        this.hashedPassword = Objects.requireNonNull(hashedPassword, "Hashed password cannot be null");
        if (username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty or whitespace");
        }
    }

    /**
     * Creates a Credentials instance from a username and a plain text password.
     * The password will be securely hashed before storage.
     *
     * @param username          The username.
     * @param plainTextPassword The plain text password to be hashed.
     * @return A new Credentials instance.
     * @throws NullPointerException     if username or plainTextPassword is null.
     * @throws IllegalArgumentException if username or plainTextPassword is empty/blank.
     */
    public static Credential createWithPlainTextPassword(String username, String plainTextPassword) {
        Objects.requireNonNull(username, "Username cannot be null");
        Objects.requireNonNull(plainTextPassword, "Password cannot be null");
        if (username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty or whitespace");
        }
        if (plainTextPassword.isEmpty()) { // Check specifically for empty password
            throw new IllegalArgumentException("Password cannot be empty");
        }

        String hashedPassword = PasswordUtil.hashPassword(plainTextPassword);

        return new Credential(username, hashedPassword);
    }

    // --- Getters ---

    /**
     * Gets the username.
     *
     * @return The username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username - for SimpleXML use only.
     *
     * @param username The username
     */
    public void setUsername(String username) {
        Objects.requireNonNull(username, "Username cannot be null");
        
        if (username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty or whitespace");
        }
        
        this.username = username;
    }

    /**
     * Gets the hashed password.
     *
     * @return The hashed password
     */
    public String getHashedPassword() {
        return hashedPassword;
    }

    /**
     * Sets the hashed password - for SimpleXML use only.
     *
     * @param hashedPassword The hashed password
     */
    public void setHashedPassword(String hashedPassword) {
        // Check if username is null
        Objects.requireNonNull(this.username, "Username cannot be null");
        
        if (hashedPassword == null) {
            throw new NullPointerException("Hashed password cannot be null");
        }
        
        if (hashedPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Hashed password cannot be empty or whitespace");
        }
        
        this.hashedPassword = hashedPassword;
    }

    // --- Functionality ---

    /**
     * Checks if the provided plain text password matches the stored hashed password.
     *
     * @param plainTextPassword The plain text password to check.
     * @return true if the password matches, false otherwise.
     */
    public boolean checkPassword(String plainTextPassword) {
        if (plainTextPassword == null) {
            return false;
        }
        return PasswordUtil.checkPassword(plainTextPassword, this.hashedPassword);
    }

    /**
     * Compares this credential with another object for equality.
     * Note: Equality is based only on username, not password.
     *
     * @param o The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Credential that = (Credential) o;
        return Objects.equals(username, that.username);
    }

    /**
     * Returns a hash code value for this credential.
     * Note: Hash code is based only on username, not password.
     *
     * @return A hash code value
     */
    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    /**
     * Returns a string representation of this credential.
     * Note: The hash password is hidden for security reasons.
     *
     * @return A string representation
     */
    @Override
    public String toString() {
        return "Credentials{" +
                "username='" + username + '\'' +
                // Avoid logging the hash unless necessary for specific debugging
                ", hashedPassword='[PROTECTED]" +
                '}';
    }
}