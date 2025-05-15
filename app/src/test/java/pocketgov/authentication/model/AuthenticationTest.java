package pocketgov.authentication.model;

import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.presenter.StorageContract;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import pocketgov.authentication.util.TestDataGenerator;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Authentication model class
 * 
 * @author Zerun Li @u8014096
 */
public class AuthenticationTest {

    @Mock
    private StorageContract mockStorageContract;
    
    private Authentication authentication;
    private List<User> testUsers;
    
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        
        // Create test user list
        testUsers = TestDataGenerator.createTestUserList();
        
        // Configure mock storage contract to return test user list
        when(mockStorageContract.executeRequest(any())).thenAnswer(invocation -> {
            StorageRequest<?> request = invocation.getArgument(0);
            if (request.getOperationType() == OperationType.READ) {
                return StorageResponse.successRead("Read success", testUsers, request.getUuid());
            } else if (request.getOperationType() == OperationType.WRITE) {
                return StorageResponse.successWrite("Write success", request.getUuid());
            }
            return StorageResponse.failure("Unsupported operation", request.getOperationType(), request.getUuid());
        });
        
        // Initialize Authentication instance
        authentication = new Authentication(mockStorageContract);
        authentication.initialize(); // Load test users
    }
    
    @Test
    public void testConstructorAndInitialization() {
        // Verify constructor and initialization
        verify(mockStorageContract, times(1)).executeRequest(any(StorageRequest.class));
        
        // Ensure user list is loaded correctly
        List<User> loadedUsers = authentication.getUserList();
        assertEquals(testUsers.size(), loadedUsers.size());
        
        // No logged in user in initial state
        assertNull(authentication.getLoggedInUser());
    }
    
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullStorageContract() {
        // Using null storage contract should throw NullPointerException
        new Authentication(null);
    }
    
    @Test
    public void testIsEmpty() {
        // Test username and password validation
        assertTrue(authentication.isEmpty(null, "password"));
        assertTrue(authentication.isEmpty("", "password"));
        assertTrue(authentication.isEmpty("  ", "password"));
        assertTrue(authentication.isEmpty("username", null));
        assertTrue(authentication.isEmpty("username", ""));
        assertFalse(authentication.isEmpty("username", "password"));
    }
    
    @Test
    public void testFindUserByUsername() {
        // Test finding user by username
        Optional<User> foundUser = authentication.findUserByUsername("test1");
        assertTrue(foundUser.isPresent());
        assertEquals("test1", foundUser.get().getUsername());
        
        // Test finding non-existent user
        Optional<User> notFoundUser = authentication.findUserByUsername("nonexistent");
        assertFalse(notFoundUser.isPresent());
        
        // Test empty username or null
        assertFalse(authentication.findUserByUsername("").isPresent());
        assertFalse(authentication.findUserByUsername(null).isPresent());
    }
    
    @Test
    public void testFindLoggedUser() {
        // Test finding logged user method
        assertTrue(authentication.findLoggedUser("test1"));
        assertFalse(authentication.findLoggedUser("nonexistent"));
    }
    
    @Test
    public void testAuthenticate() {
        // Test successful authentication
        assertTrue(authentication.authenticate("test1", "password1"));
        assertNotNull(authentication.getLoggedInUser());
        assertEquals("test1", authentication.getLoggedInUser().getUsername());
        
        // Test wrong password
        authentication.logout(); // Log out first
        assertFalse(authentication.authenticate("test1", "wrongpassword"));
        assertNull(authentication.getLoggedInUser());
        
        // Test nonexistent user
        assertFalse(authentication.authenticate("nonexistent", "password"));
        assertNull(authentication.getLoggedInUser());
        
        // Test empty username or password
        assertFalse(authentication.authenticate("", "password"));
        assertFalse(authentication.authenticate("username", ""));
        assertFalse(authentication.authenticate(null, null));
    }
    
    @Test
    public void testLogout() {
        // Login user
        authentication.authenticate("test1", "password1");
        assertNotNull(authentication.getLoggedInUser());
        
        // Test logout
        authentication.logout();
        assertNull(authentication.getLoggedInUser());
    }
    
    @Test
    public void testGetLoggedInUserDetails() {
        // Login user
        authentication.authenticate("test1", "password1");
        User loggedInUser = testUsers.get(0); // test1 user
        
        // Test getting logged in user details
        assertEquals(loggedInUser.getNickname(), authentication.getLoggedInUserNickname().get());
        assertEquals(loggedInUser.getPhotoUrl(), authentication.getLoggedInUserPhotoUrl().get());
        
        // Should return empty Optional in non-logged in state
        authentication.logout();
        assertFalse(authentication.getLoggedInUserNickname().isPresent());
        assertFalse(authentication.getLoggedInUserPhotoUrl().isPresent());
    }
    
    @Test
    public void testGetUserList() {
        // Test getting user list returns a copy
        List<User> userList1 = authentication.getUserList();
        List<User> userList2 = authentication.getUserList();
        
        // Should be different object instances (copies)
        assertNotSame(userList1, userList2);
        
        // Should be the same content
        assertEquals(userList1.size(), userList2.size());
        for (int i = 0; i < userList1.size(); i++) {
            assertEquals(userList1.get(i), userList2.get(i));
        }
    }
    
    @Test
    public void testUpdateUser() {
        // Get test user and create a copy
        User originalUser = testUsers.get(0);
        User userToUpdate = new User(
            originalUser.getCredentials(), 
            originalUser.getNickname(), 
            originalUser.getPhotoUrl(), 
            originalUser.getPhotoUuid(),
            originalUser.getUserIdentity()
        );
        userToUpdate.setNickname("updated nickname");
        
        // Test successful update
        assertTrue(authentication.updateUser(userToUpdate));
        
        // Verify update is effective
        Optional<User> updatedUser = authentication.findUserByUsername(userToUpdate.getUsername());
        assertTrue(updatedUser.isPresent());
        assertEquals("updated nickname", updatedUser.get().getNickname());
        
        // Test updating nonexistent user
        User nonExistentUser = TestDataGenerator.createTestUser("nonexistent", "password");
        assertFalse(authentication.updateUser(nonExistentUser));
        
        // Test empty user update
        assertFalse(authentication.updateUser(null));
    }
    
    @Test
    public void testSaveUsersToStorage() {
        // Test saving users to storage
        assertTrue(authentication.saveUsersToStorage());
        
        // Verify if write method of storage contract is called
        ArgumentCaptor<StorageRequest> requestCaptor = ArgumentCaptor.forClass(StorageRequest.class);
        verify(mockStorageContract, atLeastOnce()).executeRequest(requestCaptor.capture());
        
        // Find write operation request
        List<StorageRequest> capturedRequests = requestCaptor.getAllValues();
        boolean writeRequestFound = false;
        for (StorageRequest request : capturedRequests) {
            if (request.getOperationType() == OperationType.WRITE) {
                writeRequestFound = true;
                assertEquals(testUsers.size(), ((List<User>)request.getData()).size());
                break;
            }
        }
        assertTrue("Should send write request", writeRequestFound);
    }
    
    @Test
    public void testLoadUsersFromStorageFailure() {
        // Configure mock storage contract to return failure
        reset(mockStorageContract);
        when(mockStorageContract.executeRequest(any())).thenReturn(
                StorageResponse.failure("Mock read failure", OperationType.READ, UUID.randomUUID()));
        
        // Reinitialize, this will attempt to load users but will fail
        Authentication authWithFailedLoad = new Authentication(mockStorageContract);
        authWithFailedLoad.initialize();
        
        // Even if loading fails, the user list should be initialized to an empty list, not null
        assertNotNull(authWithFailedLoad.getUserList());
        assertTrue(authWithFailedLoad.getUserList().isEmpty());
    }
    
    @Test
    public void testLoadUsersFromStorageException() {
        // Configure mock storage contract to throw exception
        reset(mockStorageContract);
        when(mockStorageContract.executeRequest(any())).thenThrow(new RuntimeException("Mock storage exception"));
        
        // Reinitialize, this will attempt to load users but will throw an exception
        Authentication authWithException = new Authentication(mockStorageContract);
        authWithException.initialize(); // Should execute normally, internal exception will be caught and initialized to an empty list
        
        // Even if an exception occurs, the user list should be initialized to an empty list, not null
        assertNotNull(authWithException.getUserList());
        assertTrue(authWithException.getUserList().isEmpty());
    }
} 