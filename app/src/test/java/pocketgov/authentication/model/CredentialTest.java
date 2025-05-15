package pocketgov.authentication.model;

import com.pocketgov.authentication.model.Credential;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Credential模型类的单元测试
 */
public class CredentialTest {

    private final String username = "testuser";
    private final String password = "password123";

    @Test
    public void testCreateWithPlainTextPassword() {
        // 测试使用明文密码创建凭证
        Credential credential = Credential.createWithPlainTextPassword(username, password);
        
        // 验证凭证对象
        assertNotNull(credential);
        assertEquals(username, credential.getUsername());
        assertTrue(credential.checkPassword(password));
        assertFalse(credential.checkPassword("wrongpassword"));
        
        // 验证密码已被加密（不应与原始密码相同）
        assertNotEquals(password, credential.getHashedPassword());
    }
    
    @Test(expected = NullPointerException.class)
    public void testCreateWithNullUsername() {
        // 测试使用null用户名应抛出NullPointerException
        Credential.createWithPlainTextPassword(null, password);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithEmptyUsername() {
        // 测试使用空用户名应抛出IllegalArgumentException
        Credential.createWithPlainTextPassword("", password);
    }
    
    @Test(expected = NullPointerException.class)
    public void testCreateWithNullPassword() {
        // 测试使用null密码应抛出NullPointerException
        Credential.createWithPlainTextPassword(username, null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithEmptyPassword() {
        // 测试使用空密码应抛出IllegalArgumentException
        Credential.createWithPlainTextPassword(username, "");
    }
    
    @Test
    public void testConstructWithHashedPassword() {
        // 首先创建一个带有密码哈希的凭证
        Credential original = Credential.createWithPlainTextPassword(username, password);
        String hashedPassword = original.getHashedPassword();
        
        // 使用默认构造函数创建新凭证，然后设置哈希密码
        Credential fromHashed = new Credential();
        fromHashed.setUsername(username);
        fromHashed.setHashedPassword(hashedPassword);
        
        // 验证新凭证对象
        assertEquals(username, fromHashed.getUsername());
        assertEquals(hashedPassword, fromHashed.getHashedPassword());
        assertTrue(fromHashed.checkPassword(password));
    }
    
    @Test(expected = NullPointerException.class)
    public void testConstructWithHashedPasswordNullUsername() {
        // 测试使用null用户名应抛出NullPointerException
        Credential credential = new Credential();
        credential.setUsername(null);
        credential.setHashedPassword("hashedpassword");
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testConstructWithHashedPasswordEmptyUsername() {
        // 测试使用空用户名应抛出IllegalArgumentException
        Credential credential = new Credential();
        credential.setUsername("");
        credential.setHashedPassword("hashedpassword");
    }
    
    @Test(expected = NullPointerException.class)
    public void testConstructWithHashedPasswordNullHash() {
        // 测试使用null哈希应抛出NullPointerException
        Credential credential = new Credential();
        credential.setUsername(username);
        credential.setHashedPassword(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testConstructWithHashedPasswordEmptyHash() {
        // 测试使用空哈希应抛出IllegalArgumentException
        Credential credential = new Credential();
        credential.setUsername(username);
        credential.setHashedPassword("");
    }
    
    @Test
    public void testDefaultConstructor() {
        // 测试默认构造函数
        Credential credential = new Credential();
        assertEquals("", credential.getUsername());
        assertEquals("", credential.getHashedPassword());
    }
    
    @Test
    public void testSettersAndGetters() {
        // 创建凭证并测试setter方法
        Credential credential = new Credential();
        credential.setUsername(username);
        
        // 由于不能直接设置明文密码，我们使用另一个凭证的哈希密码
        Credential temp = Credential.createWithPlainTextPassword("temp", password);
        String hashedPassword = temp.getHashedPassword();
        credential.setHashedPassword(hashedPassword);
        
        // 验证getter方法
        assertEquals(username, credential.getUsername());
        assertEquals(hashedPassword, credential.getHashedPassword());
        assertTrue(credential.checkPassword(password));
    }
    
    @Test
    public void testEqualsAndHashCode() {
        // 创建两个具有相同用户名的凭证
        Credential credential1 = Credential.createWithPlainTextPassword(username, password);
        Credential credential2 = Credential.createWithPlainTextPassword(username, "differentpassword");
        
        // 创建具有不同用户名的凭证
        Credential differentCredential = Credential.createWithPlainTextPassword("different", password);
        
        // 测试相等性（基于用户名）
        assertEquals(credential1, credential1); // 自反性
        assertEquals(credential1, credential2); // 相同用户名的凭证应相等
        assertNotEquals(credential1, differentCredential); // 不同用户名的凭证不应相等
        assertNotEquals(credential1, null); // 与null比较
        assertNotEquals(credential1, new Object()); // 与其他类型比较
        
        // 测试哈希码（相同用户名的凭证应有相同哈希码）
        assertEquals(credential1.hashCode(), credential2.hashCode());
    }
    
    @Test
    public void testToString() {
        // 测试toString方法包含用户名但不包含密码
        Credential credential = Credential.createWithPlainTextPassword(username, password);
        String credentialString = credential.toString();
        
        assertTrue(credentialString.contains(username));
        assertFalse(credentialString.contains(password)); // 明文密码不应出现
        assertFalse(credentialString.contains(credential.getHashedPassword())); // 哈希密码不应出现
    }
} 