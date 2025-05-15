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
 * Authentication模型类的单元测试
 */
public class AuthenticationTest {

    @Mock
    private StorageContract mockStorageContract;
    
    private Authentication authentication;
    private List<User> testUsers;
    
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        
        // 创建测试用户列表
        testUsers = TestDataGenerator.createTestUserList();
        
        // 配置mock存储契约以返回测试用户列表
        when(mockStorageContract.executeRequest(any())).thenAnswer(invocation -> {
            StorageRequest<?> request = invocation.getArgument(0);
            if (request.getOperationType() == OperationType.READ) {
                return StorageResponse.successRead("读取成功", testUsers, request.getUuid());
            } else if (request.getOperationType() == OperationType.WRITE) {
                return StorageResponse.successWrite("写入成功", request.getUuid());
            }
            return StorageResponse.failure("不支持的操作", request.getOperationType(), request.getUuid());
        });
        
        // 初始化Authentication实例
        authentication = new Authentication(mockStorageContract);
        authentication.initialize(); // 加载测试用户
    }
    
    @Test
    public void testConstructorAndInitialization() {
        // 验证构造函数和初始化
        verify(mockStorageContract, times(1)).executeRequest(any(StorageRequest.class));
        
        // 确保用户列表已正确加载
        List<User> loadedUsers = authentication.getUserList();
        assertEquals(testUsers.size(), loadedUsers.size());
        
        // 初始状态下没有登录用户
        assertNull(authentication.getLoggedInUser());
    }
    
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullStorageContract() {
        // 使用null存储契约应抛出NullPointerException
        new Authentication(null);
    }
    
    @Test
    public void testIsEmpty() {
        // 测试用户名和密码验证
        assertTrue(authentication.isEmpty(null, "password"));
        assertTrue(authentication.isEmpty("", "password"));
        assertTrue(authentication.isEmpty("  ", "password"));
        assertTrue(authentication.isEmpty("username", null));
        assertTrue(authentication.isEmpty("username", ""));
        assertFalse(authentication.isEmpty("username", "password"));
    }
    
    @Test
    public void testFindUserByUsername() {
        // 测试查找用户
        Optional<User> foundUser = authentication.findUserByUsername("test1");
        assertTrue(foundUser.isPresent());
        assertEquals("test1", foundUser.get().getUsername());
        
        // 测试找不到用户
        Optional<User> notFoundUser = authentication.findUserByUsername("nonexistent");
        assertFalse(notFoundUser.isPresent());
        
        // 测试空用户名或null
        assertFalse(authentication.findUserByUsername("").isPresent());
        assertFalse(authentication.findUserByUsername(null).isPresent());
    }
    
    @Test
    public void testFindLoggedUser() {
        // 测试查找用户方法的简单包装
        assertTrue(authentication.findLoggedUser("test1"));
        assertFalse(authentication.findLoggedUser("nonexistent"));
    }
    
    @Test
    public void testAuthenticate() {
        // 测试成功认证
        assertTrue(authentication.authenticate("test1", "password1"));
        assertNotNull(authentication.getLoggedInUser());
        assertEquals("test1", authentication.getLoggedInUser().getUsername());
        
        // 测试密码错误
        authentication.logout(); // 先登出
        assertFalse(authentication.authenticate("test1", "wrongpassword"));
        assertNull(authentication.getLoggedInUser());
        
        // 测试用户不存在
        assertFalse(authentication.authenticate("nonexistent", "password"));
        assertNull(authentication.getLoggedInUser());
        
        // 测试空用户名或密码
        assertFalse(authentication.authenticate("", "password"));
        assertFalse(authentication.authenticate("username", ""));
        assertFalse(authentication.authenticate(null, null));
    }
    
    @Test
    public void testLogout() {
        // 登录用户
        authentication.authenticate("test1", "password1");
        assertNotNull(authentication.getLoggedInUser());
        
        // 测试登出
        authentication.logout();
        assertNull(authentication.getLoggedInUser());
    }
    
    @Test
    public void testGetLoggedInUserDetails() {
        // 登录用户
        authentication.authenticate("test1", "password1");
        User loggedInUser = testUsers.get(0); // test1用户
        
        // 测试获取登录用户详情
        assertEquals(loggedInUser.getNickname(), authentication.getLoggedInUserNickname().get());
        assertEquals(loggedInUser.getPhotoUrl(), authentication.getLoggedInUserPhotoUrl().get());
        
        // 未登录状态下应返回空Optional
        authentication.logout();
        assertFalse(authentication.getLoggedInUserNickname().isPresent());
        assertFalse(authentication.getLoggedInUserPhotoUrl().isPresent());
    }
    
    @Test
    public void testGetUserList() {
        // 测试获取用户列表返回的是副本
        List<User> userList1 = authentication.getUserList();
        List<User> userList2 = authentication.getUserList();
        
        // 应该是不同的对象实例（副本）
        assertNotSame(userList1, userList2);
        
        // 但内容应该相同
        assertEquals(userList1.size(), userList2.size());
        for (int i = 0; i < userList1.size(); i++) {
            assertEquals(userList1.get(i), userList2.get(i));
        }
    }
    
    @Test
    public void testUpdateUser() {
        // 获取测试用户并创建一个副本
        User originalUser = testUsers.get(0);
        User userToUpdate = new User(
            originalUser.getCredentials(), 
            originalUser.getNickname(), 
            originalUser.getPhotoUrl(), 
            originalUser.getPhotoUuid(),
            originalUser.getUserIdentity()
        );
        userToUpdate.setNickname("更新的昵称");
        
        // 测试成功更新
        assertTrue(authentication.updateUser(userToUpdate));
        
        // 验证更新生效
        Optional<User> updatedUser = authentication.findUserByUsername(userToUpdate.getUsername());
        assertTrue(updatedUser.isPresent());
        assertEquals("更新的昵称", updatedUser.get().getNickname());
        
        // 测试更新不存在的用户
        User nonExistentUser = TestDataGenerator.createTestUser("nonexistent", "password");
        assertFalse(authentication.updateUser(nonExistentUser));
        
        // 测试空用户更新
        assertFalse(authentication.updateUser(null));
    }
    
    @Test
    public void testSaveUsersToStorage() {
        // 测试保存用户到存储
        assertTrue(authentication.saveUsersToStorage());
        
        // 验证是否调用了存储契约的写入方法
        ArgumentCaptor<StorageRequest> requestCaptor = ArgumentCaptor.forClass(StorageRequest.class);
        verify(mockStorageContract, atLeastOnce()).executeRequest(requestCaptor.capture());
        
        // 找到写操作的请求
        List<StorageRequest> capturedRequests = requestCaptor.getAllValues();
        boolean writeRequestFound = false;
        for (StorageRequest request : capturedRequests) {
            if (request.getOperationType() == OperationType.WRITE) {
                writeRequestFound = true;
                assertEquals(testUsers.size(), ((List<User>)request.getData()).size());
                break;
            }
        }
        assertTrue("应该发送写入请求", writeRequestFound);
    }
    
    @Test
    public void testLoadUsersFromStorageFailure() {
        // 配置mock存储契约返回失败
        reset(mockStorageContract);
        when(mockStorageContract.executeRequest(any())).thenReturn(
                StorageResponse.failure("模拟读取失败", OperationType.READ, UUID.randomUUID()));
        
        // 重新初始化，这将尝试加载用户但会失败
        Authentication authWithFailedLoad = new Authentication(mockStorageContract);
        authWithFailedLoad.initialize();
        
        // 即使加载失败，用户列表也应该初始化为空列表，而不是null
        assertNotNull(authWithFailedLoad.getUserList());
        assertTrue(authWithFailedLoad.getUserList().isEmpty());
    }
    
    @Test
    public void testLoadUsersFromStorageException() {
        // 配置mock存储契约抛出异常
        reset(mockStorageContract);
        when(mockStorageContract.executeRequest(any())).thenThrow(new RuntimeException("模拟存储异常"));
        
        // 重新初始化，这将尝试加载用户但会抛出异常
        Authentication authWithException = new Authentication(mockStorageContract);
        authWithException.initialize(); // 应该正常执行，内部会捕获异常并初始化为空列表
        
        // 即使发生异常，用户列表也应该初始化为空列表，而不是null
        assertNotNull(authWithException.getUserList());
        assertTrue(authWithException.getUserList().isEmpty());
    }
} 