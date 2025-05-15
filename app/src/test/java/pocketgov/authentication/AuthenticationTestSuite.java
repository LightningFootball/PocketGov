package pocketgov.authentication;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import pocketgov.authentication.model.AuthenticationTest;
import pocketgov.authentication.model.CredentialTest;
import pocketgov.authentication.model.UserTest;
import pocketgov.authentication.presenter.AuthPresenterTest;

/**
 * 认证模块的测试套件，包含所有认证相关测试
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
    // 模型层测试
    UserTest.class,
    CredentialTest.class,
    AuthenticationTest.class,
    
    // 表示层测试
    AuthPresenterTest.class
})
public class AuthenticationTestSuite {
    // 测试套件不需要包含代码，它只是一个容器
    // JUnit会运行在@SuiteClasses中指定的所有测试类
} 