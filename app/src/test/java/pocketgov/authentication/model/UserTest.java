package pocketgov.authentication.model;

import com.pocketgov.authentication.model.Credential;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.model.UserIdentity;
import com.pocketgov.init.DataInitializer;
import com.pocketgov.init.UserDataBundle;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.util.IdGenerator;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class UserTest {

    private User user;
    private UserDataBundle userDataBundle;

    @Mock
    private StorageContract mockStorageContract;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        userDataBundle = DataInitializer.createUserData();
        Credential credentials = Credential.createWithPlainTextPassword(userDataBundle.getEmail(), userDataBundle.getPassword());
        user = new User(
                userDataBundle.getPersonalIdentityNumber(),
                credentials,
                userDataBundle.getNickname(),
                userDataBundle.getPhotoUuid(),
                userDataBundle.getIdentity(),
                userDataBundle.getFirstName(),
                userDataBundle.getLastName()
        );
    }

    @Test
    public void testUserConstructorAndGetters() {
        assertEquals(userDataBundle.getPersonalIdentityNumber(), user.getPersonalIdentityNumber());
        assertEquals(userDataBundle.getEmail(), user.getUsername());
        assertNotNull(user.getCredentials());
        assertEquals(userDataBundle.getNickname(), user.getNickname());
        assertEquals(userDataBundle.getPhotoUuid(), user.getPhotoUuid());
        assertEquals(userDataBundle.getIdentity(), user.getUserIdentity());
        assertEquals(userDataBundle.getFirstName(), user.getFirstName());
        assertEquals(userDataBundle.getLastName(), user.getLastName());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullPersonalIdentityNumber() {
        new User(null, Credential.createWithPlainTextPassword("test@example.com", "password"), "nickname", UUID.randomUUID(), UserIdentity.CITIZEN, "first", "last");
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullCredentials() {
        new User("12345", null, "nickname", UUID.randomUUID(), UserIdentity.CITIZEN, "first", "last");
    }

    @Test
    public void testSetUsername() {
        String newUsername = "newuser@example.com";
        user.setUsername(newUsername);
        assertEquals(newUsername, user.getUsername());
    }

    @Test
    public void testSetCredentials() {
        Credential newCredentials = Credential.createWithPlainTextPassword("newcreds@example.com", "newpass");
        user.setCredentials(newCredentials);
        assertEquals(newCredentials, user.getCredentials());
        assertEquals("newcreds@example.com", user.getUsername()); // Username should also update if credentials change username
    }

    @Test
    public void testSetNickname() {
        String newNickname = "NewNick";
        user.setNickname(newNickname);
        assertEquals(newNickname, user.getNickname());
    }

    @Test
    public void testSetPhotoUuid() {
        UUID newPhotoUuid = UUID.randomUUID();
        user.setPhotoUuid(newPhotoUuid);
        assertEquals(newPhotoUuid, user.getPhotoUuid());
    }

    @Test
    public void testSetUserIdentity() {
        UserIdentity newUserIdentity = UserIdentity.GOVERNMENT_EMPLOYEE;
        user.setUserIdentity(newUserIdentity);
        assertEquals(newUserIdentity, user.getUserIdentity());
    }

    @Test
    public void testUpdatePassword() {
        String newPassword = "newSecurePassword123";
        String oldHashedPassword = user.getCredentials().getHashedPassword();
        user.updatePassword(newPassword);
        assertNotEquals(oldHashedPassword, user.getCredentials().getHashedPassword());
        assertTrue(user.getCredentials().checkPassword(newPassword));
    }

    @Test(expected = NullPointerException.class)
    public void testUpdatePasswordNull() {
        user.updatePassword(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdatePasswordEmpty() {
        user.updatePassword("");
    }

    @Test
    public void testSetFirstName() {
        String newFirstName = "Jane";
        user.setFirstName(newFirstName);
        assertEquals(newFirstName, user.getFirstName());
    }

    @Test
    public void testSetLastName() {
        String newLastName = "Doer";
        user.setLastName(newLastName);
        assertEquals(newLastName, user.getLastName());
    }

    @Test
    public void testSetPersonalIdentityNumber() {
        String newPin = "987654321098765432";
        user.setPersonalIdentityNumber(newPin);
        assertEquals(newPin, user.getPersonalIdentityNumber());
    }

    @Test(expected = NullPointerException.class)
    public void testSetPersonalIdentityNumberNull() {
        user.setPersonalIdentityNumber(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetPersonalIdentityNumberEmpty() {
        user.setPersonalIdentityNumber(" ");
    }

    @Test
    public void testEqualsAndHashCode() {
        Credential credentials2 = Credential.createWithPlainTextPassword(userDataBundle.getEmail(), userDataBundle.getPassword());
        User user2 = new User(
                userDataBundle.getPersonalIdentityNumber(),
                credentials2,
                "Another Nickname",
                UUID.randomUUID(),
                UserIdentity.GOVERNMENT_EMPLOYEE,
                "AnotherFirst",
                "AnotherLast"
        );
        assertEquals(user, user2); // Equal based on personalIdentityNumber
        assertEquals(user.hashCode(), user2.hashCode());

        User user3 = new User(
                "DifferentPIN",
                credentials2,
                userDataBundle.getNickname(),
                userDataBundle.getPhotoUuid(),
                userDataBundle.getIdentity(),
                userDataBundle.getFirstName(),
                userDataBundle.getLastName()
        );
        assertNotEquals(user, user3);
        assertNotEquals(user.hashCode(), user3.hashCode());

        assertNotEquals(user, null);
        assertNotEquals(user, new Object());
    }

    @Test
    public void testToString() {
        String userString = user.toString();
        assertTrue(userString.contains("username='" + user.getUsername() + "'"));
        assertTrue(userString.contains("nickname='" + user.getNickname() + "'"));
        assertTrue(userString.contains("photoUuid=" + user.getPhotoUuid()));
        assertTrue(userString.contains("userIdentity=" + user.getUserIdentity()));
        assertTrue(userString.contains("firstName='" + user.getFirstName() + "'"));
        assertTrue(userString.contains("lastName='" + user.getLastName() + "'"));
        assertTrue(userString.contains("personalIdentityNumber='" + user.getPersonalIdentityNumber() + "'"));
    }
}