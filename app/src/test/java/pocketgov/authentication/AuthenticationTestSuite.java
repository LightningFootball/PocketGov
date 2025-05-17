package pocketgov.authentication;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import pocketgov.authentication.model.AuthenticationTest;
import pocketgov.authentication.model.CredentialTest;
import pocketgov.authentication.model.UserTest;
import pocketgov.authentication.presenter.AuthPresenterTest;

/**
 * Authentication module test suite, containing all authentication related tests
 * 
 * @author Zerun Li @u8014096
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
    // Model layer tests
    UserTest.class,
    CredentialTest.class,
    AuthenticationTest.class,
    
    // Presenter layer tests
    AuthPresenterTest.class
})
public class AuthenticationTestSuite {
    // Test suite does not need to contain code, it is just a container
    // JUnit will run all tests specified in @SuiteClasses
} 