package pocketgov.authentication.util;

import com.pocketgov.authentication.model.Credential;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.model.UserIdentity;
import com.pocketgov.util.IdCardNumberGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Utility class for generating sample data for tests
 * 
 * @author Zerun Li @u8014096
 */
public class TestDataGenerator {

    /**
     * Creates a test user
     *
     * @param username The username
     * @param password The password (plain text)
     * @return The created user object
     */
    public static User createTestUser(String username, String password) {
        // Generate a random personal identity number
        String personalIdentityNumber = IdCardNumberGenerator.generateRandomTestIdCard();
        String firstName = "Test";
        String lastName = "User" + username;
        // Create a credential object with the username and password
        Credential credential = Credential.createWithPlainTextPassword(username, password);
        String nickname = "Test User" + username;
        UUID photoUuid = UUID.randomUUID();
        UserIdentity identity = UserIdentity.CITIZEN;

        return new User(personalIdentityNumber,
                credential,
                nickname,
                photoUuid,
                identity,
                firstName,
                lastName);
    }

    /**
     * Creates a list containing multiple test users
     *
     * @return The list of test users
     */
    public static List<User> createTestUserList() {
        List<User> users = new ArrayList<>();

        // Add some test users
        users.add(createTestUser("test1", "password1"));
        users.add(createTestUser("test2", "password2"));
        users.add(createTestUser("admin", "admin123"));
        users.add(createTestUser("gov_employee", "gov123"));

        // Set government employee identity
        User govUser = users.get(3);
        govUser.setUserIdentity(UserIdentity.GOVERNMENT_EMPLOYEE);

        return users;
    }
}