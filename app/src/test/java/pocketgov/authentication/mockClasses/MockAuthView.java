package pocketgov.authentication.mockClasses;

import com.pocketgov.authentication.AuthContract;
import com.pocketgov.authentication.model.User;

/**
 * 模拟认证视图，实现AuthContract.View接口，用于测试
 */
public class MockAuthView implements AuthContract.View {
    private boolean showLoginSuccessCalled = false;
    private boolean showLoginFailureCalled = false;
    private boolean showInputEmptyCalled = false;
    private User loggedInUser = null;
    private String loginFailureMessage = null;

    @Override
    public void showLoginSuccess(User user) {
        showLoginSuccessCalled = true;
        loggedInUser = user;
    }

    @Override
    public void showLoginFailure(String message) {
        showLoginFailureCalled = true;
        loginFailureMessage = message;
    }

    @Override
    public void showInputEmpty() {
        showInputEmptyCalled = true;
    }

    /**
     * 重置所有标志和数据，用于每次测试之前重置状态
     */
    public void reset() {
        showLoginSuccessCalled = false;
        showLoginFailureCalled = false;
        showInputEmptyCalled = false;
        loggedInUser = null;
        loginFailureMessage = null;
    }

    /**
     * 检查是否调用了显示登录成功方法
     */
    public boolean isShowLoginSuccessCalled() {
        return showLoginSuccessCalled;
    }

    /**
     * 检查是否调用了显示登录失败方法
     */
    public boolean isShowLoginFailureCalled() {
        return showLoginFailureCalled;
    }

    /**
     * 检查是否调用了显示输入为空方法
     */
    public boolean isShowInputEmptyCalled() {
        return showInputEmptyCalled;
    }

    /**
     * 获取登录成功后的用户对象
     */
    public User getLoggedInUser() {
        return loggedInUser;
    }

    /**
     * 获取登录失败的错误消息
     */
    public String getLoginFailureMessage() {
        return loginFailureMessage;
    }
} 