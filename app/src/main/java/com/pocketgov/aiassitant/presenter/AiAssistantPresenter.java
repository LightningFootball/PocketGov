package com.pocketgov.aiassitant.presenter;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.pocketgov.aiassitant.AiassitantContract;
import com.pocketgov.aiassitant.model.ApiServiceFactory;
import com.pocketgov.aiassitant.model.ChatMessage;
import com.pocketgov.aiassitant.model.IApiService;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements the Presenter layer logic for AI assistant
 * 
 * @author Zerun Li @u8014096
 */
public class AiAssistantPresenter implements AiassitantContract.Presenter {
    private static final String TAG = "AiAssistantPresenter";
    
    // Static variable to select backend type: "HuggingFace" or "OpenAI"
    public static String AI_BACKEND = "OpenAI";
    
    private AiassitantContract.View view;
    private final List<ChatMessage> messages = new ArrayList<>();
    private final IApiService apiService;
    private final Handler mainHandler;
    
    /**
     * Creates a new AiAssistantPresenter instance
     */
    public AiAssistantPresenter() {
        // Use factory class to create API service instance
        this.apiService = ApiServiceFactory.createApiService(AI_BACKEND);
        this.mainHandler = new Handler(Looper.getMainLooper());
        
        // Add default welcome message
        addAiMessage("What can I help you with today?");
        
        // Check API configuration
        checkApiConfiguration();
    }
    
    @Override
    public void attachView(AiassitantContract.View view) {
        this.view = view;
        // Initially display all messages
        if (view != null) {
            view.displayMessages(messages);
        }
    }
    
    @Override
    public void detachView() {
        this.view = null;
    }
    
    @Override
    public void initChat(String contextJson) {
        if (contextJson == null || contextJson.isEmpty()) {
            Log.w(TAG, "No context JSON provided when initializing chat");
            return;
        }
        
        // Construct initial system message
        String systemPrompt = "You are a government service assistant. Answer my questions based on the background information, and refuse to answer unrelated questions. Remember this background information: " + contextJson;
        
        // Send system message to API
        apiService.sendMessage(systemPrompt, new ApiServiceFactory.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                // System message is not displayed in UI, only used to set context
                Log.d(TAG, "Context set successfully");
            }
            
            @Override
            public void onFailure(String errorMessage) {
                String logMessage = "Failed to set context: " + errorMessage;
                String uiMessage = "Failed to initialize chat: " + errorMessage;
                
                Log.e(TAG, logMessage);
                
                // Add detailed error message to UI
                if (view != null) {
                    view.showError(uiMessage);
                    
                    // Optional: Add an AI message displaying the error for the user to see
                    addAiMessage("Sorry, chat initialization failed. Error: " + errorMessage);
                }
            }
        });
    }
    
    @Override
    public void sendUserMessage(String messageText) {
        if (messageText == null || messageText.trim().isEmpty()) {
            return;
        }
        
        // First add user message to UI
        final ChatMessage userMessage = ChatMessage.createUserMessage(messageText);
        addMessage(userMessage);
        
        // Clear input and show loading state
        if (view != null) {
            view.clearInput();
            view.showLoading();
        }
        
        // Send message to API
        apiService.sendMessage(messageText, new ApiServiceFactory.ApiCallback() {
            @Override
            public void onSuccess(final String response) {
                mainHandler.post(() -> {
                    // Add AI response to UI
                    addAiMessage(response);
                    
                    // Hide loading state
                    if (view != null) {
                        view.hideLoading();
                    }
                });
            }
            
            @Override
            public void onFailure(final String errorMessage) {
                mainHandler.post(() -> {
                    handleApiFailure(errorMessage);
                });
            }
        });
    }
    
    /**
     * Handle API call failure
     * 
     * @param errorMessage error message
     */
    private void handleApiFailure(String errorMessage) {
        // Log detailed error
        String logMessage = "Failed to get response: " + errorMessage;
        Log.e(TAG, logMessage);
        
        // Show error message to user
        String uiErrorMessage = "Failed to get response: " + errorMessage;
        if (view != null) {
            view.showError(uiErrorMessage);
            view.hideLoading();
            
            // Add error message as AI reply so user can see detailed error in chat interface
            addAiMessage("Sorry, I couldn't respond to your message. Error: " + errorMessage);
        }
    }
    
    @Override
    public List<ChatMessage> getAllMessages() {
        return new ArrayList<>(messages);
    }
    
    /**
     * Add message to list and update UI
     * 
     * @param message message to add
     */
    private void addMessage(ChatMessage message) {
        messages.add(message);
        if (view != null) {
            view.addMessage(message);
        }
    }
    
    /**
     * Convenience method to add AI message
     * 
     * @param content message content
     */
    private void addAiMessage(String content) {
        ChatMessage aiMessage = ChatMessage.createAiMessage(content);
        addMessage(aiMessage);
    }
    
    /**
     * Show error message
     * 
     * @param errorMessage error message
     */
    private void showError(String errorMessage) {
        Log.e(TAG, errorMessage);
        if (view != null) {
            view.showError(errorMessage);
        }
    }
    
    /**
     * Check API configuration
     */
    private void checkApiConfiguration() {
        if ("HuggingFace".equals(AI_BACKEND)) {
            // Get HuggingFace API key
            String apiKey = com.pocketgov.aiassitant.model.HuggingFaceConfig.getApiKey();
            
            // If API key is empty, log warning
            if (apiKey == null || apiKey.trim().isEmpty()) {
                Log.w(TAG, "Warning: Hugging Face API key is not set. Please configure a valid API key in settings.");
                addAiMessage("Warning: I need a valid Hugging Face API key to work properly. Please configure an API key in settings.");
            }
        } else if ("OpenAI".equals(AI_BACKEND)) {
            // Get OpenAI API key
            String apiKey = com.pocketgov.aiassitant.model.OpenAIConfig.getApiKey();
            
            // If API key is empty, log warning
            if (apiKey == null || apiKey.trim().isEmpty()) {
                Log.w(TAG, "Warning: OpenAI API key is not set. Please configure a valid API key in settings.");
                addAiMessage("Warning: I need a valid OpenAI API key to work properly. Please configure an API key in settings.");
            }
        }
    }
} 