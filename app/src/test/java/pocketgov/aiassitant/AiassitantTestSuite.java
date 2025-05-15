package pocketgov.aiassitant;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import pocketgov.aiassitant.model.ChatMessageTest;

/**
 * AI Assistant module test suite, containing all AI assistant related tests
 * 
 * @author Zerun Li @u8014096
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
    // Model layer tests
    ChatMessageTest.class,
})
public class AiassitantTestSuite {
    // Test suite does not need to contain code, it is just a container
    // JUnit will run all tests specified in @SuiteClasses
} 