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
 * User模型类的单元测试
 */
public class UserTest {
    
    private User user;
    private final String username = "testuser";
    private final String password = "password123";
    private final String nickname = "测试用户";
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
        // 测试构造函数是否正确设置了属性
        assertEquals(username, user.getUsername());
        assertEquals(nickname, user.getNickname());
        assertEquals(photoUrl, user.getPhotoUrl());
        assertEquals(photoUuid, user.getPhotoUuid());
        assertEquals(UserIdentity.CITIZEN, user.getUserIdentity());
        
        // 验证凭证对象
        Credential credential = user.getCredentials();
        assertNotNull(credential);
        assertEquals(username, credential.getUsername());
        assertTrue(credential.checkPassword(password));
    }
    
    @Test
    public void testDefaultConstructor() {
        // 测试默认构造函数
        User defaultUser = new User();
        assertEquals(UserIdentity.CITIZEN, defaultUser.getUserIdentity());
    }
    
    @Test
    public void testConstructorWithDefaultIdentity() {
        // 测试不指定身份的构造函数
        Credential credential = Credential.createWithPlainTextPassword(username, password);
        User userWithDefaultIdentity = new User(credential, nickname, photoUrl, photoUuid);
        assertEquals(UserIdentity.CITIZEN, userWithDefaultIdentity.getUserIdentity());
    }
    
    @Test
    public void testUpdatePassword() {
        // 测试更新密码功能
        String newPassword = "newPassword456";
        user.updatePassword(newPassword);
        
        // 验证密码已更新
        assertTrue(user.getCredentials().checkPassword(newPassword));
        assertFalse(user.getCredentials().checkPassword(password)); // 旧密码不应再有效
    }
    
    @Test(expected = NullPointerException.class)
    public void testUpdatePasswordWithNullValue() {
        // 测试使用null密码更新应抛出NullPointerException
        user.updatePassword(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testUpdatePasswordWithEmptyValue() {
        // 测试使用空密码更新应抛出IllegalArgumentException
        user.updatePassword("");
    }
    
    @Test
    public void testSettersAndGetters() {
        // 测试各种setter和getter方法
        String newNickname = "新昵称";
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
        // 创建相同用户名但其他属性不同的用户
        Credential credential = Credential.createWithPlainTextPassword(username, "differentPassword");
        User sameUser = new User(credential, "不同昵称", "不同URL", UUID.randomUUID());
        
        // 创建不同用户名的用户
        User differentUser = new User(
                Credential.createWithPlainTextPassword("different", password),
                nickname, photoUrl, photoUuid);
        
        // 测试相等性（基于用户名）
        assertEquals(user, user); // 自反性
        assertEquals(user, sameUser); // 相同用户名的用户应相等
        assertNotEquals(user, differentUser); // 不同用户名的用户不应相等
        assertNotEquals(user, null); // 与null比较
        assertNotEquals(user, new Object()); // 与其他类型比较
        
        // 测试哈希码（相同用户名的用户应有相同哈希码）
        assertEquals(user.hashCode(), sameUser.hashCode());
    }
    
    @Test
    public void testToString() {
        // 测试toString方法包含重要信息
        String userString = user.toString();
        assertTrue(userString.contains(username));
        assertTrue(userString.contains(nickname));
        assertTrue(userString.contains(UserIdentity.CITIZEN.toString()));
    }
    
    @Test
    public void testGetUserPhotoStream() {
        // 模拟存储响应
        InputStream mockStream = mock(InputStream.class);
        when(mockStorageContract.executeRequest(any())).thenReturn(
                StorageResponse.successRead("成功", mockStream, UUID.randomUUID()));
        
        // 测试获取照片流
        Optional<InputStream> photoStream = user.getUserPhotoStream(mockStorageContract);
        assertTrue(photoStream.isPresent());
        assertSame(mockStream, photoStream.get());
    }
    
    @Test
    public void testGetUserPhotoStreamFailure() {
        // 模拟存储响应失败
        when(mockStorageContract.executeRequest(any())).thenReturn(
                StorageResponse.failure("失败", OperationType.READ, UUID.randomUUID()));
        
        // 测试获取照片流失败
        Optional<InputStream> photoStream = user.getUserPhotoStream(mockStorageContract);
        assertFalse(photoStream.isPresent());
    }
    
    // 辅助方法，用于创建mock对象
    private <T> T mock(Class<T> classToMock) {
        return org.mockito.Mockito.mock(classToMock);
    }
} 