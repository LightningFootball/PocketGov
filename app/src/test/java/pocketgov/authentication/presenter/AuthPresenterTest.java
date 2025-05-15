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
 * AuthPresenter类的单元测试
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
        // 使用null视图应抛出NullPointerException
        new AuthPresenter(null, mockAuthentication);
    }
    
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullAuthentication() {
        // 使用null模型应抛出NullPointerException
        new AuthPresenter(mockView, null);
    }
    
    @Test
    public void testAuthenticateWithEmptyInput() {
        // 配置模型返回空输入
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(true);
        
        // 测试空输入认证
        presenter.authenticate("", "");
        
        // 验证视图调用
        assertTrue(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertFalse(mockView.isShowLoginFailureCalled());
    }
    
    @Test
    public void testAuthenticateSuccess() {
        // 创建测试用户
        User testUser = TestDataGenerator.createTestUser("test1", "password1");
        
        // 配置模型返回认证成功
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(false);
        when(mockAuthentication.authenticate("test1", "password1")).thenReturn(true);
        when(mockAuthentication.getLoggedInUser()).thenReturn(testUser);
        
        // 测试成功认证
        presenter.authenticate("test1", "password1");
        
        // 验证视图调用
        assertFalse(mockView.isShowInputEmptyCalled());
        assertTrue(mockView.isShowLoginSuccessCalled());
        assertFalse(mockView.isShowLoginFailureCalled());
        assertEquals(testUser, mockView.getLoggedInUser());
    }
    
    @Test
    public void testAuthenticateSuccessButNoUser() {
        // 配置模型返回认证成功但没有登录用户对象
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(false);
        when(mockAuthentication.authenticate("test1", "password1")).thenReturn(true);
        when(mockAuthentication.getLoggedInUser()).thenReturn(null); // 返回null用户
        
        // 测试返回异常情况
        presenter.authenticate("test1", "password1");
        
        // 验证视图调用
        assertFalse(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertTrue(mockView.isShowLoginFailureCalled());
        assertTrue(mockView.getLoginFailureMessage().contains("未能获取"));
    }
    
    @Test
    public void testAuthenticateWrongUsername() {
        // 配置模型返回认证失败，用户名不存在
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(false);
        when(mockAuthentication.authenticate("nonexistent", "password")).thenReturn(false);
        when(mockAuthentication.findUserByUsername("nonexistent")).thenReturn(Optional.empty());
        
        // 测试用户名不存在的认证
        presenter.authenticate("nonexistent", "password");
        
        // 验证视图调用
        assertFalse(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertTrue(mockView.isShowLoginFailureCalled());
        assertEquals("Invalid Username", mockView.getLoginFailureMessage());
    }
    
    @Test
    public void testAuthenticateWrongPassword() {
        // 创建测试用户
        User testUser = TestDataGenerator.createTestUser("test1", "password1");
        
        // 配置模型返回认证失败，密码错误
        when(mockAuthentication.isEmpty(anyString(), anyString())).thenReturn(false);
        when(mockAuthentication.authenticate("test1", "wrongpassword")).thenReturn(false);
        when(mockAuthentication.findUserByUsername("test1")).thenReturn(Optional.of(testUser));
        
        // 测试密码错误的认证
        presenter.authenticate("test1", "wrongpassword");
        
        // 验证视图调用
        assertFalse(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertTrue(mockView.isShowLoginFailureCalled());
        assertEquals("Wrong Password", mockView.getLoginFailureMessage());
    }
    
    @Test
    public void testDetachView() {
        // 首先测试正常情况
        presenter.authenticate("test1", "password1");
        
        // 执行视图分离
        presenter.detachView();
        
        // 重置Mock视图状态
        mockView.reset();
        
        // 分离后调用presenter应不再影响视图
        presenter.authenticate("test1", "password1");
        
        // 确认视图方法没有被调用
        assertFalse(mockView.isShowInputEmptyCalled());
        assertFalse(mockView.isShowLoginSuccessCalled());
        assertFalse(mockView.isShowLoginFailureCalled());
    }
    
    @Test
    public void testIntegrationWithRealDependencies() {
        // 创建真实依赖
        MockStorageContract storageContract = new MockStorageContract();
        List<User> testUsers = TestDataGenerator.createTestUserList();
        
        // 使用反射获取Authentication类中定义的UUID常量
        UUID AUTH_USER_LIST_UUID = null;
        try {
            java.lang.reflect.Field field = Authentication.class.getDeclaredField("AUTH_USER_LIST_UUID");
            field.setAccessible(true);
            AUTH_USER_LIST_UUID = (UUID) field.get(null);
        } catch (Exception e) {
            fail("无法获取AUTH_USER_LIST_UUID常量: " + e.getMessage());
        }
        
        // 添加用户列表到存储
        storageContract.addUserListToStorage(AUTH_USER_LIST_UUID, testUsers);
        
        // 创建真实Authentication对象和Presenter
        Authentication authentication = new Authentication(storageContract);
        authentication.initialize();
        
        MockAuthView view = new MockAuthView();
        AuthContract.Presenter realPresenter = new AuthPresenter(view, authentication);
        
        // 测试验证成功
        realPresenter.authenticate("test1", "password1");
        assertTrue(view.isShowLoginSuccessCalled());
        assertNotNull(view.getLoggedInUser());
        assertEquals("test1", view.getLoggedInUser().getUsername());
        
        // 重置并测试密码错误
        view.reset();
        realPresenter.authenticate("test1", "wrongpassword");
        assertTrue(view.isShowLoginFailureCalled());
        assertEquals("Wrong Password", view.getLoginFailureMessage());
        
        // 重置并测试用户名不存在
        view.reset();
        realPresenter.authenticate("nonexistent", "password");
        assertTrue(view.isShowLoginFailureCalled());
        assertEquals("Invalid Username", view.getLoginFailureMessage());
        
        // 重置并测试空输入
        view.reset();
        realPresenter.authenticate("", "");
        assertTrue(view.isShowInputEmptyCalled());
    }
} 