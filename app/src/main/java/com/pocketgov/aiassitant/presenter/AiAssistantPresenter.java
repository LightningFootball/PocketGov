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
    
    // 欢迎消息
    private ChatMessage welcomeMessage;
    
    // 标记欢迎消息是否已显示在UI上
    private boolean welcomeMessageDisplayed = false;
    
    /**
     * Creates a new AiAssistantPresenter instance
     */
    public AiAssistantPresenter() {
        // Use factory class to create API service instance
        this.apiService = ApiServiceFactory.createApiService(AI_BACKEND);
        this.mainHandler = new Handler(Looper.getMainLooper());
        
        // 创建欢迎消息，但不添加到历史记录中
        this.welcomeMessage = ChatMessage.createAiMessage("What can I help you with today?");
        this.welcomeMessageDisplayed = false;  // 初始状态为未显示
        
        // Check API configuration
        checkApiConfiguration();
    }
    
    @Override
    public void attachView(AiassitantContract.View view) {
        this.view = view;
        
        // 如果初始化后View才被附加，直接显示欢迎消息
        if (view != null) {
            if (messages.isEmpty() || 
                (messages.size() > 0 && isBackgroundMessage(messages.get(0)))) {
                // 仅显示欢迎消息，隐藏背景信息
                view.addMessage(welcomeMessage);
                welcomeMessageDisplayed = true;  // 标记欢迎消息已显示
            } else {
                // 仅显示可见的消息（非背景信息）
                List<ChatMessage> visibleMessages = new ArrayList<>();
                for (ChatMessage message : messages) {
                    if (!isBackgroundMessage(message)) {
                        visibleMessages.add(message);
                        // 如果欢迎消息已在消息列表中，标记为已显示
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
        
        // 记录背景信息大小
        Log.d(TAG, "Background context JSON size: " + contextJson.length() + " characters");
        
        // 构建背景信息消息
        String backgroundPrompt = "You are a government service AI assistant specializing in passport information. " +
                "Strictly answer questions based ONLY on the following background information. Do not use external knowledge. " +
                "If the information is not in the background, state that you cannot provide an answer based on the available data. " +
                "Refuse to answer questions unrelated to the provided passport information or background. " +
                "Reply in the language of the user. Background Information: " + contextJson;
        // 记录完整提示大小
        Log.d(TAG, "Complete prompt size: " + backgroundPrompt.length() + " characters");
        
        // 创建初始化用户消息（使用USER角色）
        ChatMessage userContextMessage = new ChatMessage(
                "context_" + System.currentTimeMillis(),
                backgroundPrompt,
                ChatMessage.MessageType.USER,  // 使用USER角色设置上下文
                System.currentTimeMillis()
        );
        
        // 将背景信息消息添加到历史记录中，但不显示在UI上
        messages.add(userContextMessage);
        
        // 创建临时消息列表，仅包含初始化消息
        List<ChatMessage> initialMessages = new ArrayList<>();
        initialMessages.add(userContextMessage);
        
        // 记录发送的消息角色
        Log.d(TAG, "Sending initial context with role: " + (userContextMessage.isUserMessage() ? "USER" : "AI"));
        
        // 发送系统消息以设置上下文
        apiService.sendMessageWithHistory(initialMessages, new ApiServiceFactory.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                // 上下文设置成功，记录日志但不向UI添加消息
                Log.d(TAG, "Context set successfully, initial response: " + response.substring(0, Math.min(100, response.length())) + "...");
                
                // 将模型的初始响应添加到历史记录，但不显示在UI上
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
                
                // 仅记录错误，不向用户显示，因为这是隐藏的初始化过程
                // 正常情况下，用户只会看到默认欢迎消息
            }
        });
    }
    
    @Override
    public void sendUserMessage(String messageText) {
        if (messageText == null || messageText.trim().isEmpty()) {
            return;
        }
        
        // 如果这是第一条用户消息（不考虑背景消息），添加欢迎消息到历史记录
        boolean isFirstUserMessage = true;
        for (ChatMessage message : messages) {
            if (!isBackgroundMessage(message) && message.isUserMessage()) {
                isFirstUserMessage = false;
                break;
            }
        }
        
        // 如果是第一条用户消息，添加欢迎消息到历史记录（但不重复显示到UI）
        if (isFirstUserMessage && !welcomeMessageDisplayed) {
            // 仅添加到历史记录，不重复添加到UI
            messages.add(welcomeMessage);
            welcomeMessageDisplayed = true;
        }
        
        // 添加用户消息到UI
        final ChatMessage userMessage = ChatMessage.createUserMessage(messageText);
        addMessage(userMessage);
        
        // 清除输入并显示加载状态
        if (view != null) {
            view.clearInput();
            view.showLoading();
        }
        
        // 发送消息历史到API而不仅仅是当前消息
        apiService.sendMessageWithHistory(messages, new ApiServiceFactory.ApiCallback() {
            @Override
            public void onSuccess(final String response) {
                mainHandler.post(() -> {
                    // 添加AI响应到UI
                    addAiMessage(response);
                    
                    // 隐藏加载状态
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
        // 返回所有消息的副本
        return new ArrayList<>(messages);
    }
    
    /**
     * 获取所有可见消息（不包括背景信息）
     * 
     * @return 可见消息列表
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
                // 替换欢迎消息内容，而不是添加新消息
                welcomeMessage = ChatMessage.createAiMessage("Warning: I need a valid Hugging Face API key to work properly. Please configure an API key in settings.");
            }
        } else if ("OpenAI".equals(AI_BACKEND)) {
            // Get OpenAI API key
            String apiKey = com.pocketgov.aiassitant.model.OpenAIConfig.getApiKey();
            
            // If API key is empty, log warning
            if (apiKey == null || apiKey.trim().isEmpty()) {
                Log.w(TAG, "Warning: OpenAI API key is not set. Please configure a valid API key in settings.");
                // 替换欢迎消息内容，而不是添加新消息
                welcomeMessage = ChatMessage.createAiMessage("Warning: I need a valid OpenAI API key to work properly. Please configure an API key in settings.");
            }
        }
    }
    
    /**
     * 判断消息是否为背景信息（不应该显示在UI上）
     * 
     * @param message 需要判断的消息
     * @return 是否为背景信息
     */
    private boolean isBackgroundMessage(ChatMessage message) {
        return message.getContent().contains("background information") || 
               message.getMessageId().startsWith("context_") ||
               message.getMessageId().startsWith("initial_response_");
    }
} 