package com.pocketgov.authentication.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.pocketgov.repository.FileType;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.util.IdGenerator;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Handles user authentication logic and manages user data.
 * Loads user data from storage upon initialization.
 *
 * @author Zerun Li @u8014096
 */
public class Authentication implements Serializable {
    private List<User> userList = new ArrayList<>();
    private User loggedInUser = null;
    private final StorageContract storageContract;

    private static final UUID AUTH_USER_LIST_UUID = IdGenerator.generateNameBasedUuid("auth_user_collection");
    private static final Type AUTH_USER_LIST_TYPE = new TypeReference<List<User>>() {}.getType();

    /**
     * Constructs an Authentication instance.
     * Data loading is deferred until initialize() is called.
     *
     * @param storageContract The storage contract implementation to use for data loading.
     */
    public Authentication(StorageContract storageContract) {
        this.storageContract = Objects.requireNonNull(storageContract, "StorageContract cannot be null");
    }

    /**
     * Initializes the Authentication service by loading user data from storage.
     * This should be called after ensuring necessary data (like test data) exists in storage.
     */
    public void initialize() {
        loadUsersFromStorage();
    }

    /**
     * Loads the list of users from the storage system.
     * Handles potential errors during the loading process.
     */
    private void loadUsersFromStorage() {
        StorageRequest<List<User>> readRequest = new StorageRequest.Builder<List<User>>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(AUTH_USER_LIST_UUID)
                .classType(AUTH_USER_LIST_TYPE)
                .build();

        try {
            StorageResponse<List<User>> response = storageContract.executeRequest(readRequest);
            if (response.isSuccess() && response.getData() != null) {
                this.userList = new ArrayList<>(response.getData()); // Use a mutable copy
                System.out.println("Successfully loaded " + this.userList.size() + " users from storage.");
            } else {
                System.err.println("Failed to load users from storage: " + response.getMessage());
                // Initialize with an empty list to prevent NullPointerExceptions later
                this.userList = new ArrayList<>();
            }
        } catch (Exception e) {
            System.err.println("Exception occurred while loading users from storage for UUID: " + AUTH_USER_LIST_UUID);
            e.printStackTrace();
            // Initialize with an empty list in case of critical failure
            this.userList = new ArrayList<>();
        }
    }

    /**
     * Checks if the provided username and password fields are empty or null.
     *
     * @param username The username input.
     * @param password The password input.
     * @return true if either username or password is null or empty/whitespace, false otherwise.
     */
    public boolean isEmpty(String username, String password) {
        return username == null || username.trim().isEmpty() || password == null || password.isEmpty();
    }

    /**
     * Finds a user by their username.
     *
     * @param username The username to search for.
     * @return An Optional containing the User if found, otherwise an empty Optional.
     */
    public Optional<User> findUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return userList.stream()
                .filter(user -> username.equals(user.getUsername()))
                .findFirst();
    }

    /**
     * Authenticates a user based on username and password.
     * If authentication is successful, the user is marked as logged in.
     *
     * @param username The username.
     * @param password The plain text password.
     * @return true if authentication is successful, false otherwise.
     */
    public boolean authenticate(String username, String password) {
        Optional<User> userOptional = findUserByUsername(username);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (user.getCredentials().checkPassword(password)) {
                this.loggedInUser = user; // Set the logged-in user
                return true;
            }
        }
        this.loggedInUser = null; // Clear logged-in user on failure
        return false;
    }

    /**
     * Checks if a user with the given username exists.
     * This method name aligns with its usage in AuthPresenterImpl.
     *
     * @param username The username to check.
     * @return true if a user with the username exists, false otherwise.
     */
    public boolean findLoggedUser(String username) {
        return findUserByUsername(username).isPresent();
    }

    /**
     * Gets the currently logged-in user.
     *
     * @return The logged-in User object, or null if no user is logged in.
     */
    public User getLoggedInUser() {
        return loggedInUser;
    }

    /**
     * Logs out the current user.
     */
    public void logout() {
        this.loggedInUser = null;
    }

    // --- Methods to get details of the logged-in user --- //

    /**
     * Gets the nickname of the currently logged-in user.
     * 
     * @return An Optional containing the nickname if a user is logged in,
     *         otherwise an empty Optional.
     */
    public Optional<String> getLoggedInUserNickname() {
        return Optional.ofNullable(loggedInUser).map(User::getNickname);
    }

    /**
     * Gets the photo URL of the currently logged-in user.
     * 
     * @return An Optional containing the photo URL if a user is logged in,
     *         otherwise an empty Optional.
     */
    public Optional<String> getLoggedInUserPhotoUrl() {
        return Optional.ofNullable(loggedInUser).map(User::getPhotoUrl);
    }

    /**
     * Gets the complete list of users.
     * 
     * @return A copy of the current user list to prevent external modification.
     */
    public List<User> getUserList() {
        return new ArrayList<>(userList); // Return a copy to prevent external modification
    }
    
    /**
     * Updates user information and saves to storage.
     * 
     * @param user The updated user object.
     * @return true if the update and save were successful, false otherwise.
     */
    public boolean updateUser(User user) {
        if (user == null || user.getUsername() == null) {
            return false;
        }
        
        // Find and replace the user
        for (int i = 0; i < userList.size(); i++) {
            if (userList.get(i).getUsername().equals(user.getUsername())) {
                userList.set(i, user);
                
                // Also update the logged-in user object if it's the current user
                if (loggedInUser != null && loggedInUser.getUsername().equals(user.getUsername())) {
                    loggedInUser = user;
                }
                
                // Save the updated user list
                return saveUsersToStorage();
            }
        }
        
        return false; // User not found
    }
    
    /**
     * Saves the current user list to the storage system.
     * 
     * @return true if saved successfully, false otherwise.
     */
    public boolean saveUsersToStorage() {
        StorageRequest<List<User>> writeRequest = new StorageRequest.Builder<List<User>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(AUTH_USER_LIST_UUID)
                .data(userList)
                .structuredWriteType(FileType.XML)
                .build();
                
        try {
            StorageResponse<List<User>> response = storageContract.executeRequest(writeRequest);
            if (response.isSuccess()) {
                System.out.println("Successfully saved " + this.userList.size() + " users to storage.");
                return true;
            } else {
                System.err.println("Failed to save users to storage: " + response.getMessage());
                return false;
            }
        } catch (Exception e) {
            System.err.println("Exception occurred while saving users to storage: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}

