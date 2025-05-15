package pocketgov.aiassitant.mockClasses;

import com.pocketgov.aiassitant.model.ApiServiceFactory;
import com.pocketgov.aiassitant.model.ChatMessage;
import com.pocketgov.aiassitant.model.IApiService;

import java.util.List;

/**
 * Mock ApiService implementation for testing
 *
 * @author Zerun Li @u8014096
 */
public class MockApiService implements IApiService {
    private boolean shouldSucceed = true;
    private String mockResponse = "This is a mock response";
    private String mockErrorMessage = "Mock error";

    @Override
    public void sendMessage(String message, ApiServiceFactory.ApiCallback callback) {
        if (shouldSucceed) {
            callback.onSuccess(mockResponse);
        } else {
            callback.onFailure(mockErrorMessage);
        }
    }

    @Override
    public void sendMessageWithHistory(List<ChatMessage> messages, ApiServiceFactory.ApiCallback callback) {
        if (shouldSucceed) {
            callback.onSuccess(mockResponse);
        } else {
            callback.onFailure(mockErrorMessage);
        }
    }

    /**
     * Set whether API call should succeed
     */
    public void setShouldSucceed(boolean shouldSucceed) {
        this.shouldSucceed = shouldSucceed;
    }

    /**
     * Set mock response
     */
    public void setMockResponse(String response) {
        this.mockResponse = response;
    }

    /**
     * Set mock error message
     */
    public void setMockErrorMessage(String errorMessage) {
        this.mockErrorMessage = errorMessage;
    }
} 