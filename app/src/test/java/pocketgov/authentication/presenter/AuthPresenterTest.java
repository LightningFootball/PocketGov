package pocketgov.authentication.presenter;

import com.pocketgov.authentication.AuthContract;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.presenter.AuthPresenter;
import com.pocketgov.storage.presenter.StorageContract;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import pocketgov.authentication.mockClasses.MockAuthView;
import pocketgov.authentication.mockClasses.MockStorageContract;
import pocketgov.authentication.util.TestDataGenerator;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthPresenter class
 * 
 * @author Zerun Li @u8014096
 */
public class AuthPresenterTest {

    @Mock
    private Authentication mockAuthentication;
    
    private MockAuthView mockView;
    private AuthContract.Presenter presenter;
    
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mockView = new MockAuthView();
        presenter = new AuthPresenter(mockView, mockAuthentication);
    }
    
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullView() {
        // Using null view should throw NullPointerException
        new AuthPresenter(null, mockAuthentication);
    }
    
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullAuthentication() {
        // Using null model should throw NullPointerException
        new AuthPresenter(mockView, null);
    }
    
    @Test
    public void testAuthenticateWithEmptyInput() {
        // Configure model to return empty input
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(true);
        
        // Test authentication with empty input
        presenter.authenticate("", "");
        
        // Verify view calls
        assertTrue(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertFalse(mockView.isShowLoginFailureCalled());
    }
    
    @Test
    public void testAuthenticateSuccess() {
        // Create test user
        User testUser = TestDataGenerator.createTestUser("test1", "password1");
        
        // Configure model to return successful authentication
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(false);
        when(mockAuthentication.authenticate("test1", "password1")).thenReturn(true);
        when(mockAuthentication.getLoggedInUser()).thenReturn(testUser);
        
        // Test successful authentication
        presenter.authenticate("test1", "password1");
        
        // Verify view calls
        assertFalse(mockView.isShowInputEmptyCalled());
        assertTrue(mockView.isShowLoginSuccessCalled());
        assertFalse(mockView.isShowLoginFailureCalled());
        assertEquals(testUser, mockView.getLoggedInUser());
    }
    
    @Test
    public void testAuthenticateSuccessButNoUser() {
        // Configure model to return successful authentication but no logged-in user object
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(false);
        when(mockAuthentication.authenticate("test1", "password1")).thenReturn(true);
        when(mockAuthentication.getLoggedInUser()).thenReturn(null); // Return null user
        
        // Test exception case
        presenter.authenticate("test1", "password1");
        
        // Verify view calls
        assertFalse(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertTrue(mockView.isShowLoginFailureCalled());
        assertTrue(mockView.getLoginFailureMessage().contains("failed to retrieve"));
    }
    
    @Test
    public void testAuthenticateWrongUsername() {
        // Configure model to return failed authentication, username doesn't exist
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(false);
        when(mockAuthentication.authenticate("nonexistent", "password")).thenReturn(false);
        when(mockAuthentication.findUserByUsername("nonexistent")).thenReturn(Optional.empty());
        
        // Test authentication with non-existent username
        presenter.authenticate("nonexistent", "password");
        
        // Verify view calls
        assertFalse(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertTrue(mockView.isShowLoginFailureCalled());
        assertEquals("Invalid Username", mockView.getLoginFailureMessage());
    }
    
    @Test
    public void testAuthenticateWrongPassword() {
        // Create test user
        User testUser = TestDataGenerator.createTestUser("test1", "password1");
        
        // Configure model to return failed authentication, wrong password
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(false);
        when(mockAuthentication.authenticate("test1", "wrongpassword")).thenReturn(false);
        when(mockAuthentication.findUserByUsername("test1")).thenReturn(Optional.of(testUser));
        
        // Test authentication with wrong password
        presenter.authenticate("test1", "wrongpassword");
        
        // Verify view calls
        assertFalse(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertTrue(mockView.isShowLoginFailureCalled());
        assertEquals("Wrong Password", mockView.getLoginFailureMessage());
    }
    
    @Test
    public void testDetachView() {
        // First test normal case
        presenter.authenticate("test1", "password1");
        
        // Execute view detachment
        presenter.detachView();
        
        // Reset Mock view state
        mockView.reset();
        
        // After detachment, calling presenter should no longer affect the view
        presenter.authenticate("test1", "password1");
        
        // Confirm view methods were not called
        assertFalse(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertFalse(mockView.isShowLoginFailureCalled());
    }
    
    @Test
    public void testIntegrationWithRealDependencies() {
        // Create real dependencies
        MockStorageContract storageContract = new MockStorageContract();
        List<User> testUsers = TestDataGenerator.createTestUserList();
        
        // Use reflection to get UUID constant defined in Authentication class
        UUID AUTH_USER_LIST_UUID = null;
        try {
            java.lang.reflect.Field field = Authentication.class.getDeclaredField("AUTH_USER_LIST_UUID");
            field.setAccessible(true);
            AUTH_USER_LIST_UUID = (UUID) field.get(null);
        } catch (Exception e) {
            fail("Failed to get AUTH_USER_LIST_UUID constant: " + e.getMessage());
        }
        
        // Add user list to storage
        storageContract.addUserListToStorage(AUTH_USER_LIST_UUID, testUsers);
        
        // Create real Authentication object and Presenter
        Authentication authentication = new Authentication(storageContract);
        authentication.initialize();
        
        MockAuthView view = new MockAuthView();
        AuthContract.Presenter realPresenter = new AuthPresenter(view, authentication);
        
        // Test successful authentication
        realPresenter.authenticate("test1", "password1");
        assertTrue(view.isShowLoginSuccessCalled());
        assertNotNull(view.getLoggedInUser());
        assertEquals("test1", view.getLoggedInUser().getUsername());
        
        // Reset and test wrong password
        view.reset();
        realPresenter.authenticate("test1", "wrongpassword");
        assertTrue(view.isShowLoginFailureCalled());
        assertEquals("Wrong Password", view.getLoginFailureMessage());
        
        // Reset and test username doesn't exist
        view.reset();
        realPresenter.authenticate("nonexistent", "password");
        assertTrue(view.isShowLoginFailureCalled());
        assertEquals("Invalid Username", view.getLoginFailureMessage());
        
        // Reset and test empty input
        view.reset();
        realPresenter.authenticate("", "");
        assertTrue(view.isShowInputEmptyCalled());
    }
} 