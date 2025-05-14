package com.pocketgov.authentication.model;

/**
 * Enum representing the identity of a user in the system.
 * 
 * @author Zerun Li @u8014096
 */
public enum UserIdentity {
    /**
     * Represents a government employee.
     */
    GOVERNMENT_EMPLOYEE,

    /**
     * Represents a regular citizen.
     */
    CITIZEN;
    
    /**
     * Converts a string to UserIdentity enum.
     * Called by SimpleXML framework.
     * 
     * @param value The string value
     * @return The corresponding UserIdentity enum, defaulting to CITIZEN
     */
    public static UserIdentity fromValue(String value) {
        if (value == null) {
            return CITIZEN;
        }
        try {
            return valueOf(value);
        } catch (IllegalArgumentException e) {
            return CITIZEN;
        }
    }
}