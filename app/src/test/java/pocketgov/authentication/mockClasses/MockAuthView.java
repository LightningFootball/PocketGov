package pocketgov.authentication.mockClasses;

import com.pocketgov.authentication.AuthContract;
import com.pocketgov.authentication.model.User;

/**
 * Mock authentication view, implements AuthContract.View interface, used for testing
 * 
 * @author Zerun Li @u8014096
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
     * Reset all flags and data, used to reset state before each test
     */
    public void reset() {
        showLoginSuccessCalled = false;
        showLoginFailureCalled = false;
        showInputEmptyCalled = false;
        loggedInUser = null;
        loginFailureMessage = null;
    }

    /**
     * Check if showLoginSuccess method is called
     */
    public boolean isShowLoginSuccessCalled() {
        return showLoginSuccessCalled;
    }

    /**
     * Check if showLoginFailure method is called
     */
    public boolean isShowLoginFailureCalled() {
        return showLoginFailureCalled;
    }

    /**
     * Check if showInputEmpty method is called
     */
    public boolean isShowInputEmptyCalled() {
        return showInputEmptyCalled;
    }

    /**
     * Get the user object after successful login
     */
    public User getLoggedInUser() {
        return loggedInUser;
    }

    /**
     * Get the login failure message
     */
    public String getLoginFailureMessage() {
        return loginFailureMessage;
    }
} 