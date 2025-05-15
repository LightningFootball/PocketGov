package pocketgov.authentication.model;

import com.pocketgov.authentication.model.Credential;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.model.UserIdentity;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.presenter.StorageContract;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for User model class
 * 
 * @author Zerun Li @u8014096
 */
public class UserTest {
    
    private User user;
    private final String username = "testuser";
    private final String password = "password123";
    private final String nickname = "test user";
    private final String photoUrl = "https://example.com/photo.jpg";
    private final UUID photoUuid = UUID.randomUUID();
    
    @Mock
    private StorageContract mockStorageContract;
    
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        Credential credential = Credential.createWithPlainTextPassword(username, password);
        user = new User(credential, nickname, photoUrl, photoUuid, UserIdentity.CITIZEN);
    }
    
    @Test
    public void testUserConstructor() {
        // Test that constructor correctly sets properties
        assertEquals(username, user.getUsername());
        assertEquals(nickname, user.getNickname());
        assertEquals(photoUrl, user.getPhotoUrl());
        assertEquals(photoUuid, user.getPhotoUuid());
        assertEquals(UserIdentity.CITIZEN, user.getUserIdentity());
        
        // Verify credential object
        Credential credential = user.getCredentials();
        assertNotNull(credential);
        assertEquals(username, credential.getUsername());
        assertTrue(credential.checkPassword(password));
    }
    
    @Test
    public void testDefaultConstructor() {
        // Test default constructor
        User defaultUser = new User();
        assertEquals(UserIdentity.CITIZEN, defaultUser.getUserIdentity());
    }
    
    @Test
    public void testConstructorWithDefaultIdentity() {
        // Test constructor without specifying identity
        Credential credential = Credential.createWithPlainTextPassword(username, password);
        User userWithDefaultIdentity = new User(credential, nickname, photoUrl, photoUuid);
        assertEquals(UserIdentity.CITIZEN, userWithDefaultIdentity.getUserIdentity());
    }
    
    @Test
    public void testUpdatePassword() {
        // Test update password functionality
        String newPassword = "newPassword456";
        user.updatePassword(newPassword);
        
        // Verify password has been updated
        assertTrue(user.getCredentials().checkPassword(newPassword));
        assertFalse(user.getCredentials().checkPassword(password)); // Old password should no longer be valid
    }
    
    @Test(expected = NullPointerException.class)
    public void testUpdatePasswordWithNullValue() {
        // Test that updating with null password should throw NullPointerException
        user.updatePassword(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testUpdatePasswordWithEmptyValue() {
        // Test that updating with empty password should throw IllegalArgumentException
        user.updatePassword("");
    }
    
    @Test
    public void testSettersAndGetters() {
        // Test various setter and getter methods
        String newNickname = "New Nickname";
        String newPhotoUrl = "https://example.com/new-photo.jpg";
        UUID newPhotoUuid = UUID.randomUUID();
        
        user.setNickname(newNickname);
        user.setPhotoUrl(newPhotoUrl);
        user.setPhotoUuid(newPhotoUuid);
        user.setUserIdentity(UserIdentity.GOVERNMENT_EMPLOYEE);
        
        assertEquals(newNickname, user.getNickname());
        assertEquals(newPhotoUrl, user.getPhotoUrl());
        assertEquals(newPhotoUuid, user.getPhotoUuid());
        assertEquals(UserIdentity.GOVERNMENT_EMPLOYEE, user.getUserIdentity());
    }
    
    @Test
    public void testEqualsAndHashCode() {
        // Create a user with the same username but different properties
        Credential credential = Credential.createWithPlainTextPassword(username, "differentPassword");
        User sameUser = new User(credential, "Different Nickname", "Different URL", UUID.randomUUID());
        
        // Create a user with a different username
        User differentUser = new User(
                Credential.createWithPlainTextPassword("different", password),
                nickname, photoUrl, photoUuid);
        
        // Test equality (based on username)
        assertEquals(user, user); // Reflexivity
        assertEquals(user, sameUser); // Users with the same username should be equal
        assertNotEquals(user, differentUser); // Users with different usernames should not be equal
        assertNotEquals(user, null); // Comparison with null
        assertNotEquals(user, new Object()); // Comparison with other types
        
        // Test hash code (users with the same username should have the same hash code)
        assertEquals(user.hashCode(), sameUser.hashCode());
    }
    
    @Test
    public void testToString() {
        // Test that toString method contains important information
        String userString = user.toString();
        assertTrue(userString.contains(username));
        assertTrue(userString.contains(nickname));
        assertTrue(userString.contains(UserIdentity.CITIZEN.toString()));
    }
    
    @Test
    public void testGetUserPhotoStream() {
        // Mock storage response
        InputStream mockStream = mock(InputStream.class);
        when(mockStorageContract.executeRequest(any())).thenReturn(
                StorageResponse.successRead("Success", mockStream, UUID.randomUUID()));
        
        // Test getting photo stream
        Optional<InputStream> photoStream = user.getUserPhotoStream(mockStorageContract);
        assertTrue(photoStream.isPresent());
        assertSame(mockStream, photoStream.get());
    }
    
    @Test
    public void testGetUserPhotoStreamFailure() {
        // Mock storage response failure
        when(mockStorageContract.executeRequest(any())).thenReturn(
                StorageResponse.failure("Failure", OperationType.READ, UUID.randomUUID()));
        
        // Test getting photo stream failure
        Optional<InputStream> photoStream = user.getUserPhotoStream(mockStorageContract);
        assertFalse(photoStream.isPresent());
    }
    
    // Helper method for creating mock objects
    private <T> T mock(Class<T> classToMock) {
        return org.mockito.Mockito.mock(classToMock);
    }
}