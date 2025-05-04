package com.pocketgov.authentication.model;

import com.pocketgov.authentication.utils.PasswordUtil;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents user credential (username and hashed password).
 * This class is immutable. Use the static factory method to create instances.
 *
 * @author Zerun Li
 */
public final class Credential implements Serializable {

    // Fields are final for immutability
    private final String username;
    // Stores the HASHED password
    private final String hashedPassword;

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
     * @param username The username.
     * @param plainTextPassword The plain text password to be hashed.
     * @return A new Credentials instance.
     * @throws NullPointerException if username or plainTextPassword is null.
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

    public String getUsername() {
        return username;
    }

    // Optional: Getter for the hash (use with caution, maybe not needed publicly)
    // public String getHashedPassword() {
    //     return hashedPassword;
    // }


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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Credential that = (Credential) o;
        return Objects.equals(username, that.username) &&
                Objects.equals(hashedPassword, that.hashedPassword);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, hashedPassword);
    }

    @Override
    public String toString() {
        return "Credentials{" +
                "username='" + username + '\'' +
                // Avoid logging the hash unless necessary for specific debugging
                ", hashedPassword='[PROTECTED]" +
                '}';
    }
}