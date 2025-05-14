package com.pocketgov.authentication.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility class providing password hashing and verification methods.
 * Uses BCryptPasswordEncoder for secure password handling.
 *
 * @author Zerun Li @u8014096
 */
public class PasswordUtil {
    // TODO: Change to the default strength value of 10 for the production release
    private static final int STRENGTH = 4; // BCrypt strength factor
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(STRENGTH);

    /**
     * Hashes a password using BCrypt.
     *
     * @param password the password to hash
     * @return the hashed password
     */
    public static String hashPassword(String password) {
        return encoder.encode(password);
    }

    /**
     * Checks if a plaintext password matches a hashed password.
     *
     * @param plaintextPassword the plaintext password
     * @param hashedPassword    the hashed password
     * @return true if the passwords match, false otherwise
     */
    public static boolean checkPassword(String plaintextPassword, String hashedPassword) {
        return encoder.matches(plaintextPassword, hashedPassword);
    }
}