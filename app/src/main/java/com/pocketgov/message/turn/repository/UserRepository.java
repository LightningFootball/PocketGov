package com.pocketgov.message.turn.repository;

import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;

import java.util.Optional;
import java.util.UUID;
/**
 * The UserRepository class is responsible for managing user-related data and operations.
 *
 * @author Zhongwei Zhang
 */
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

    @Override
    public void detachView() {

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
}
