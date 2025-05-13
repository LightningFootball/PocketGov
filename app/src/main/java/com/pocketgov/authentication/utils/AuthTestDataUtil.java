package com.pocketgov.authentication.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.pocketgov.authentication.model.Credential;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.model.UserIdentity;
import com.pocketgov.repository.FileType;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.util.IdGenerator;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Utility class for initializing authentication test data using StorageContract.
 * Generates a list of random User objects and stores them via the storage middleware.
 *
 * @author Zerun Li
 */
public class AuthTestDataUtil {

    // Define a UUID and Type for the user list storage
    private static final UUID AUTH_USER_LIST_UUID = IdGenerator.generateNameBasedUuid("auth_user_collection");
    private static final Type AUTH_USER_LIST_TYPE = new TypeReference<List<User>>() {}.getType();
    private static final int NUMBER_OF_USERS = 2500; // Number of users to generate

    /**
     * Flag to force re-initialization of test data, regardless of existing data.
     */
    // TODO: unbelievable bug, if this is set to true, minio can't save or load files.
    private static final boolean FORCE_REINITIALIZE = false; // Set to true to always overwrite

    // Private constructor to prevent instantiation
    private AuthTestDataUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Initializes the storage with sample user data using the provided StorageContract.
     * Checks FORCE_REINITIALIZE flag first. If false, attempts to read existing data.
     * If data exists and matches expected size, skips initialization.
     * Otherwise (or if FORCE_REINITIALIZE is true), generates and writes new data.
     *
     * @param storageContract The storage contract implementation to use.
     * @return true if initialization was successful or skipped appropriately, false otherwise.
     */
    public static boolean initializeTestData(StorageContract storageContract) {
        // 1. Check the force reinitialize flag
        if (FORCE_REINITIALIZE) {
            System.out.println("FORCE_REINITIALIZE is true. Proceeding directly to data generation and writing for UUID: " + AUTH_USER_LIST_UUID);
        } else {
            // 2. Attempt to read existing data first (only if not forcing reinitialization)
            StorageRequest<List<User>> readRequest = new StorageRequest.Builder<List<User>>()
                    .operationType(OperationType.READ)
                    .storageType(StorageType.STRUCTURED)
                    .uuid(AUTH_USER_LIST_UUID)
                    .classType(AUTH_USER_LIST_TYPE)
                    .build();

            try {
                StorageResponse<List<User>> readResponse = storageContract.executeRequest(readRequest);
                // If data exists and has the expected number of users, no need to initialize
                if (readResponse.isSuccess() && readResponse.getData() != null && readResponse.getData().size() == NUMBER_OF_USERS) {
                    System.out.println("Auth test data with expected size (" + NUMBER_OF_USERS + ") already exists for UUID: " + AUTH_USER_LIST_UUID + ". Skipping initialization.");
                    return true;
                } else if (readResponse.isSuccess() && readResponse.getData() != null) {
                    // Log if data exists but size is wrong, then proceed to overwrite
                    System.out.println("Auth test data exists for UUID: " + AUTH_USER_LIST_UUID + " but size (" + readResponse.getData().size() + ") does not match expected (" + NUMBER_OF_USERS + "). Proceeding with initialization.");
                } else {
                    // Log if read was successful but data is null (e.g., file not found)
                    System.out.println("No existing auth test data found for UUID: " + AUTH_USER_LIST_UUID + ". Proceeding with initialization.");
                }
                // If read failed, proceed to write (handled implicitly by falling through)

            } catch (Exception e) {
                // Log read error but proceed to write, as the goal is to ensure data exists
                System.err.println("Exception occurred while checking existing auth test data for UUID: " + AUTH_USER_LIST_UUID + ". Proceeding with initialization. Error: " + e.getMessage());
                // e.printStackTrace(); // Optional: uncomment for detailed debugging
            }
        }

        // 3. Generate and write new data (if forced or if read check indicated need)
        System.out.println("Initializing/Overwriting auth test data for UUID: " + AUTH_USER_LIST_UUID);
        List<User> userList = createSampleUserList(NUMBER_OF_USERS);

        StorageRequest<List<User>> writeRequest = new StorageRequest.Builder<List<User>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(AUTH_USER_LIST_UUID)
                .data(userList)
                .structuredWriteType(FileType.XML)
                .build();

        try {
            StorageResponse<List<User>> writeResponse = storageContract.executeRequest(writeRequest);
            if (!writeResponse.isSuccess()) {
                System.err.println("Failed to initialize auth test data via storage: " + writeResponse.getMessage());
            } else {
                 // Update the success message to reflect the intended number of users
                 System.out.println("Successfully wrote/overwrote " + userList.size() + " users (intended: " + NUMBER_OF_USERS + ") to storage with UUID: " + AUTH_USER_LIST_UUID);
            }
            return writeResponse.isSuccess();
        } catch (Exception e) {
            System.err.println("Exception occurred during auth test data initialization write for UUID: " + AUTH_USER_LIST_UUID);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Creates a list of sample User objects with random data.
     *
     * @param count The number of User objects to generate.
     * @return A list containing randomly generated User data entries.
     */
    private static List<User> createSampleUserList(int count) {
        List<User> users = new ArrayList<>();
        Random random = new Random();

        // Add fixed user data first (Assigning identities)
        Credential cred1 = Credential.createWithPlainTextPassword("comp2100@anu.edu.au", "comp2100");
        User user1 = new User(cred1, "COMP2100 Student", "https://example.com/photos/default.jpg", IdGenerator.generateNameBasedUuid("avatar_0"), UserIdentity.CITIZEN);
        users.add(user1);

        Credential cred2 = Credential.createWithPlainTextPassword("comp6442@anu.edu.au", "comp6442");
        User user2 = new User(cred2, "COMP6442 Student", "https://example.com/photos/default.jpg", IdGenerator.generateNameBasedUuid("avatar_1"), UserIdentity.GOVERNMENT_EMPLOYEE);
        users.add(user2);
        
        // Fixed user avatar UUID for testing. This value is generated from 'gov_avatar'.
        Credential cred3 = Credential.createWithPlainTextPassword("gov", "gov");
        User user3 = new User(cred3, "Admin User", "https://example.com/photos/gov.jpg", UUID.fromString("1bca8d21-e067-35ae-8b8c-bc5603df707e"), UserIdentity.GOVERNMENT_EMPLOYEE);
        users.add(user3);

        Credential credCitizen = Credential.createWithPlainTextPassword("citizen", "citizen");
        User user4 = new User(credCitizen, "Test User", "https://example.com/photos/test.jpg", IdGenerator.generateNameBasedUuid("avatar_1"), UserIdentity.CITIZEN);
        users.add(user4);

        // Adjust the count for random users
        int randomUserCount = Math.max(0, count - users.size());

        String[] domains = {"example.com", "test.org", "sample.net", "domain.io"};
        String[] firstNames = {"Alex", "Jamie", "Chris", "Taylor", "Jordan", "Morgan", "Casey", "Riley", "Skyler", "Dakota"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez", "Martinez"};

        for (int i = 0; i < randomUserCount; i++) { // Use adjusted count
            String firstName = firstNames[random.nextInt(firstNames.length)];
            String lastName = lastNames[random.nextInt(lastNames.length)];
            // Ensure username uniqueness is handled if necessary, here it's probabilistic
            String username = (firstName.toLowerCase() + "." + lastName.toLowerCase() + random.nextInt(1000) + "@" + domains[random.nextInt(domains.length)]).replaceAll(" ", "");
            String password = "password" + random.nextInt(10000); // Simple password generation
            String nickname = firstName + " " + lastName.substring(0, 1) + ".";

            String avatarName = "avatar_" + (random.nextInt(5) + 2);
            UUID photoUuid = IdGenerator.generateNameBasedUuid(avatarName);
            String photoUrl = "https://example.com/photos/" + photoUuid.toString() + ".jpg";

            // Create credentials with plain text password (hashing happens within Credential class)
            Credential credentials = Credential.createWithPlainTextPassword(username, password);

            // Randomly assign identity (e.g., 10% chance of being a government employee)
            UserIdentity identity = (random.nextInt(10) == 0) ? UserIdentity.GOVERNMENT_EMPLOYEE : UserIdentity.CITIZEN;

            // Create a User object with identity
            User user = new User(credentials, nickname, photoUrl, photoUuid, identity);
            users.add(user);
        }

        return users;
    }
}