package pocketgov.authentication.model;

import com.pocketgov.authentication.model.Credential;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Credential model class
 * 
 * @author Zerun Li @u8014096
 */
public class CredentialTest {

    private final String username = "testuser";
    private final String password = "password123";

    @Test
    public void testCreateWithPlainTextPassword() {
        // Test creating credential with plain text password
        Credential credential = Credential.createWithPlainTextPassword(username, password);
        
        // Verify credential object
        assertNotNull(credential);
        assertEquals(username, credential.getUsername());
        assertTrue(credential.checkPassword(password));
        assertFalse(credential.checkPassword("wrongpassword"));
        
        // Verify password is hashed (should not match original password)
        assertNotEquals(password, credential.getHashedPassword());
    }
    
    @Test(expected = NullPointerException.class)
    public void testCreateWithNullUsername() {
        // Test that null username throws NullPointerException
        Credential.createWithPlainTextPassword(null, password);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithEmptyUsername() {
        // Test that empty username throws IllegalArgumentException
        Credential.createWithPlainTextPassword("", password);
    }
    
    @Test(expected = NullPointerException.class)
    public void testCreateWithNullPassword() {
        // Test that null password throws NullPointerException
        Credential.createWithPlainTextPassword(username, null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithEmptyPassword() {
        // Test that empty password throws IllegalArgumentException
        Credential.createWithPlainTextPassword(username, "");
    }
    
    @Test
    public void testConstructWithHashedPassword() {
        // First create a credential with password hash
        Credential original = Credential.createWithPlainTextPassword(username, password);
        String hashedPassword = original.getHashedPassword();
        
        // Create new credential using default constructor then set hashed password
        Credential fromHashed = new Credential();
        fromHashed.setUsername(username);
        fromHashed.setHashedPassword(hashedPassword);
        
        // Verify new credential object
        assertEquals(username, fromHashed.getUsername());
        assertEquals(hashedPassword, fromHashed.getHashedPassword());
        assertTrue(fromHashed.checkPassword(password));
    }
    
    @Test(expected = NullPointerException.class)
    public void testConstructWithHashedPasswordNullUsername() {
        // Test that null username throws NullPointerException
        Credential credential = new Credential();
        credential.setUsername(null);
        credential.setHashedPassword("hashedpassword");
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testConstructWithHashedPasswordEmptyUsername() {
        // Test that empty username throws IllegalArgumentException
        Credential credential = new Credential();
        credential.setUsername("");
        credential.setHashedPassword("hashedpassword");
    }
    
    @Test(expected = NullPointerException.class)
    public void testConstructWithHashedPasswordNullHash() {
        // Test that null hash throws NullPointerException
        Credential credential = new Credential();
        credential.setUsername(username);
        credential.setHashedPassword(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testConstructWithHashedPasswordEmptyHash() {
        // Test that empty hash throws IllegalArgumentException
        Credential credential = new Credential();
        credential.setUsername(username);
        credential.setHashedPassword("");
    }
    
    @Test
    public void testDefaultConstructor() {
        // Test default constructor
        Credential credential = new Credential();
        assertNull(credential.getUsername());
        assertNull(credential.getHashedPassword());
    }
    
    @Test
    public void testSettersAndGetters() {
        // Create credential and test setter methods
        Credential credential = new Credential();
        credential.setUsername(username);
        
        // Since we can't set plain text password directly, use hash from another credential
        Credential temp = Credential.createWithPlainTextPassword("temp", password);
        String hashedPassword = temp.getHashedPassword();
        credential.setHashedPassword(hashedPassword);
        
        // Verify getter methods
        assertEquals(username, credential.getUsername());
        assertEquals(hashedPassword, credential.getHashedPassword());
        assertTrue(credential.checkPassword(password));
    }
    
    @Test
    public void testEqualsAndHashCode() {
        // Create two credentials with same username
        Credential credential1 = Credential.createWithPlainTextPassword(username, password);
        Credential credential2 = Credential.createWithPlainTextPassword(username, "differentpassword");
        
        // Create credential with different username
        Credential differentCredential = Credential.createWithPlainTextPassword("different", password);
        
        // Test equality (based on username)
        assertEquals(credential1, credential1); // Reflexivity
        assertEquals(credential1, credential2); // Credentials with same username should be equal
        assertNotEquals(credential1, differentCredential); // Credentials with different usernames should not be equal
        assertNotEquals(credential1, null); // Comparison with null
        assertNotEquals(credential1, new Object()); // Comparison with other type
        
        // Test hash code (credentials with same username should have same hash code)
        assertEquals(credential1.hashCode(), credential2.hashCode());
    }
    
    @Test
    public void testToString() {
        // Test toString contains username but not passwords
        Credential credential = Credential.createWithPlainTextPassword(username, password);
        String credentialString = credential.toString();
        
        assertTrue(credentialString.contains(username));
        assertFalse(credentialString.contains(password)); // Plain text password should not appear
        assertFalse(credentialString.contains(credential.getHashedPassword())); // Hashed password should not appear
    }
} 