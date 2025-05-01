package com.pocketgov.authentication.model;

import org.bouncycastle.crypto.generators.BCrypt;

/**
 *
 *
 * @author Ying Chang
 * @author Zerun Li
 */
public class Credentials {
    //The username from input.
    private String username;
    //The password from input.
    private String password;

    private BCrypt bcrypt;

    /**
     * Construct a user's access information object
     * @param username the username from input.
     * @param password the password from input.
     */
    public Credentials(String username, String password){
        this.username = username;
        this.password = password;
    }

    /**
     * Set the username
     * @param username the new username to be set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Set the password
     * @param password the new password to be set
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Get the username
     * @return the username from input
     */
    public String getUsername(){
        return username;
    }

    /**
     * Get the password
     * @return the password from input
     */
    public String getPassword(){
        return password;
    }
}
