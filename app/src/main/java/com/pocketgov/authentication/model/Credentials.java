package com.pocketgov.authentication.model;

/**
 * This class represents a user's login access information, including their username and password. The functions
 * are used to store and receive user credentials for authentication purposes.
 *
 * @author Ying Chang
 * @author Zerun Li
 */
public class AccessInfo {
    //The username from input.
    private String username;
    //The password from input.
    private String password;

    /**
     * Construct a user's access information object
     * @param username the username from input.
     * @param password the password from input.
     */
    public AccessInfo(String username, String password){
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
