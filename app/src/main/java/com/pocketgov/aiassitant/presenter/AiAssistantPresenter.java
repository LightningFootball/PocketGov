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
    private final List<ChatMessage> messages = new ArrayList<>();
    private final IApiService apiService;
    private final Handler mainHandler;
    private AiassitantContract.View view;
    // Welcome message
    private ChatMessage welcomeMessage;

    // Mark if welcome message has been displayed in UI
    private boolean welcomeMessageDisplayed = false;

    /**
     * Creates a new AiAssistantPresenter instance
     */
    public AiAssistantPresenter() {
        // Use factory class to create API service instance
        this.apiService = ApiServiceFactory.createApiService(AI_BACKEND);
        this.mainHandler = new Handler(Looper.getMainLooper());

        // Create welcome message, but not added to history
        this.welcomeMessage = ChatMessage.createAiMessage("What can I help you with today? (AI also makes mistakes. Please verify important information.)");
        this.welcomeMessageDisplayed = false;  // Initial state is not displayed

        // Check API configuration
        checkApiConfiguration();
    }

    @Override
    public void attachView(AiassitantContract.View view) {
        this.view = view;

        // If view is attached after initialization, display welcome message directly
        if (view != null) {
            if (messages.isEmpty() ||
                    (messages.size() > 0 && isBackgroundMessage(messages.get(0)))) {
                // Only display welcome message, hide background information
                view.addMessage(welcomeMessage);
                welcomeMessageDisplayed = true;  // Mark welcome message as displayed
            } else {
                // Only display visible messages (non-background information)
                List<ChatMessage> visibleMessages = new ArrayList<>();
                for (ChatMessage message : messages) {
                    if (!isBackgroundMessage(message)) {
                        visibleMessages.add(message);
                        // If welcome message is in message list, mark as displayed
                        if (message.getContent().equals(welcomeMessage.getContent()) &&
                                message.getType() == welcomeMessage.getType()) {
                            welcomeMessageDisplayed = true;
                        }
                    }
                }
                view.displayMessages(visibleMessages);
            }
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

        // Record background information size
        Log.d(TAG, "Background context JSON size: " + contextJson.length() + " characters");

        // Build background information message
        String backgroundPrompt = "You are a government service AI assistant. " +
                "Strictly answer questions based ONLY on the following background information. Do not use external knowledge. " +
                "If the information is not in the background, state that you cannot provide an answer based on the available data. " +
                "Refuse to answer questions unrelated to the provided background. " +
                "Always respond in the English" +
                "" +
                "You should not care what language that background information used. " +
                "Background Information: " + contextJson;
        // Record complete prompt size
        Log.d(TAG, "Complete prompt size: " + backgroundPrompt.length() + " characters");

        // Create initial user message (using USER role)
        ChatMessage userContextMessage = new ChatMessage(
                "context_" + System.currentTimeMillis(),
                backgroundPrompt,
                ChatMessage.MessageType.USER,  // Use USER role to set context
                System.currentTimeMillis()
        );

        // Add background information message to history, but not displayed in UI
        messages.add(userContextMessage);

        // Create temporary message list, only contains initial message
        List<ChatMessage> initialMessages = new ArrayList<>();
        initialMessages.add(userContextMessage);

        // Record the role of the message being sent
        Log.d(TAG, "Sending initial context with role: " + (userContextMessage.isUserMessage() ? "USER" : "AI"));

        // Send system message to set context
        apiService.sendMessageWithHistory(initialMessages, new ApiServiceFactory.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                // Context set successfully, record log but not add message to UI
                Log.d(TAG, "Context set successfully, initial response: " + response.substring(0, Math.min(100, response.length())) + "...");

                // Add initial response to history, but not displayed in UI
                ChatMessage initialResponseMessage = new ChatMessage(
                        "initial_response_" + System.currentTimeMillis(),
                        response,
                        ChatMessage.MessageType.AI,
                        System.currentTimeMillis()
                );
                messages.add(initialResponseMessage);
            }

            @Override
            public void onFailure(String errorMessage) {
                String logMessage = "Failed to set context: " + errorMessage;

                Log.e(TAG, logMessage);

                // Record error, but not show to user, because this is hidden initialization process
                // Normally, user will only see default welcome message
            }
        });
    }

    @Override
    public void sendUserMessage(String messageText) {
        if (messageText == null || messageText.trim().isEmpty()) {
            return;
        }

        // If this is the first user message (not considering background message), add welcome message to history
        boolean isFirstUserMessage = true;
        for (ChatMessage message : messages) {
            if (!isBackgroundMessage(message) && message.isUserMessage()) {
                isFirstUserMessage = false;
                break;
            }
        }

        // If this is the first user message, add welcome message to history (but not display to UI again)
        if (isFirstUserMessage && !welcomeMessageDisplayed) {
            // Only add to history, not add to UI again
            messages.add(welcomeMessage);
            welcomeMessageDisplayed = true;
        }

        // Add user message to UI
        final ChatMessage userMessage = ChatMessage.createUserMessage(messageText);
        addMessage(userMessage);

        // Clear input and show loading status
        if (view != null) {
            view.clearInput();
            view.showLoading();
        }

        // Send message history to API instead of only current message
        apiService.sendMessageWithHistory(messages, new ApiServiceFactory.ApiCallback() {
            @Override
            public void onSuccess(final String response) {
                mainHandler.post(() -> {
                    // Add AI response to UI
                    addAiMessage(response);

                    // Hide loading status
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
        // Return a copy of all messages
        return new ArrayList<>(messages);
    }

    /**
     * Get all visible messages (excluding background information)
     *
     * @return visible messages list
     */
    public List<ChatMessage> getVisibleMessages() {
        List<ChatMessage> visibleMessages = new ArrayList<>();
        for (ChatMessage message : messages) {
            if (!isBackgroundMessage(message)) {
                visibleMessages.add(message);
            }
        }
        return visibleMessages;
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
                // Replace welcome message content, not add new message
                welcomeMessage = ChatMessage.createAiMessage("Warning: I need a valid Hugging Face API key to work properly. Please configure an API key in settings.");
            }
        } else if ("OpenAI".equals(AI_BACKEND)) {
            // Get OpenAI API key
            String apiKey = com.pocketgov.aiassitant.model.OpenAIConfig.getApiKey();

            // If API key is empty, log warning
            if (apiKey == null || apiKey.trim().isEmpty()) {
                Log.w(TAG, "Warning: OpenAI API key is not set. Please configure a valid API key in settings.");
                // Replace welcome message content, not add new message
                welcomeMessage = ChatMessage.createAiMessage("Warning: I need a valid OpenAI API key to work properly. Please configure an API key in settings.");
            }
        }
    }

    /**
     * Determine if the message is background information (should not be displayed in UI)
     *
     * @param message message to check
     * @return true if it is background information, false otherwise
     */
    private boolean isBackgroundMessage(ChatMessage message) {
        return message.getContent().contains("background information") ||
                message.getMessageId().startsWith("context_") ||
                message.getMessageId().startsWith("initial_response_");
    }
} 