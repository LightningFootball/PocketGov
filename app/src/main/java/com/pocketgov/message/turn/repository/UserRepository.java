package com.pocketgov.message.turn.repository;

import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;

import java.util.Optional;
import java.util.UUID;

public class UserRepository implements IUserRepository {
    private final Authentication authentication;

    /**
     * Constructs a UserRepository instance.
     *
     * @param authentication The Authentication instance to use for user data operations.
     */
    public UserRepository(Authentication authentication) {
        this.authentication = authentication;
    }

    /**
     * Checks if a user with the given username exists.
     *
     * @param username The username to check.
     * @return true if the user exists, false otherwise.
     */
    public boolean doesUserExist(String username) {
        return authentication.findUserByUsername(username).isPresent();
    }


    /**
     * Retrieves a user by their username.
     *
     * @param username The username to search for.
     * @return An Optional containing the User if found, otherwise an empty Optional.
     */
    public Optional<User> getUserByUsername(String username) {
        return authentication.findUserByUsername(username);
    }
//    /**
//     * Retrieves a user's UUID by their username.
//     *
//     * @param username The username to search for.
//     * @return The UUID of the user if found, otherwise null.
//     */
//    public UUID getPhotoUuidByUsername(String username) {
//        Optional<User> userOptional = authentication.findUserByUsername(username);
//        return userOptional.map(User::getPhotoUuid).orElse(null);
//    }
//
//    /**
//     * Retrieves a user's photo URL by their username.
//     *
//     * @param username The username to search for.
//     * @return The photo URL of the user if found, otherwise null.
//     */
//    public String getPhotoUrlByUsername(String username) {
//        Optional<User> userOptional = authentication.findUserByUsername(username);
//        return userOptional.map(User::getPhotoUrl).orElse(null);
//    }
}
