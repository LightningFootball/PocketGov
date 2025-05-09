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
 * 实现AI助手的Presenter层逻辑
 */
public class AiAssistantPresenter implements AiassitantContract.Presenter {
    private static final String TAG = "AiAssistantPresenter";
    
    // 静态变量，用于选择后端类型："HuggingFace" 或 "OpenAI"
    public static String AI_BACKEND = "OpenAI";
    
    private AiassitantContract.View view;
    private final List<ChatMessage> messages = new ArrayList<>();
    private final IApiService apiService;
    private final Handler mainHandler;
    
    /**
     * 创建新的AiAssistantPresenter实例
     */
    public AiAssistantPresenter() {
        // 使用工厂类创建API服务实例
        this.apiService = ApiServiceFactory.createApiService(AI_BACKEND);
        this.mainHandler = new Handler(Looper.getMainLooper());
        
        // 添加默认的欢迎消息
        addAiMessage("What can I help you with today?");
        
        // 检查API配置
        checkApiConfiguration();
    }
    
    @Override
    public void attachView(AiassitantContract.View view) {
        this.view = view;
        // 初始显示所有消息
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
            Log.w(TAG, "初始化聊天时没有提供上下文JSON");
            return;
        }
        
        // 构造初始系统消息
        String systemPrompt = "你是一个政府服务助手，依据背景信息回答我的问题，并拒绝回答不相关问题。记住这个背景信息：" + contextJson;
        
        // 发送系统消息到API
        apiService.sendMessage(systemPrompt, new ApiServiceFactory.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                // 系统消息不显示在UI中，仅用于设置上下文
                Log.d(TAG, "上下文设置成功");
            }
            
            @Override
            public void onFailure(String errorMessage) {
                String logMessage = "设置上下文失败: " + errorMessage;
                String uiMessage = "初始化聊天失败: " + errorMessage;
                
                Log.e(TAG, logMessage);
                
                // 添加详细的错误信息到UI
                if (view != null) {
                    view.showError(uiMessage);
                    
                    // 可选：添加一条AI消息显示错误信息，让用户看到
                    addAiMessage("抱歉，初始化聊天失败。错误信息：" + errorMessage);
                }
            }
        });
    }
    
    @Override
    public void sendUserMessage(String messageText) {
        if (messageText == null || messageText.trim().isEmpty()) {
            return;
        }
        
        // 先添加用户消息到UI
        final ChatMessage userMessage = ChatMessage.createUserMessage(messageText);
        addMessage(userMessage);
        
        // 清空输入框并显示加载状态
        if (view != null) {
            view.clearInput();
            view.showLoading();
        }
        
        // 发送消息到API
        apiService.sendMessage(messageText, new ApiServiceFactory.ApiCallback() {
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
     * 处理API调用失败
     * 
     * @param errorMessage 错误信息
     */
    private void handleApiFailure(String errorMessage) {
        // 记录详细错误到日志
        String logMessage = "获取回复失败: " + errorMessage;
        Log.e(TAG, logMessage);
        
        // 显示错误消息给用户
        String uiErrorMessage = "获取回复失败: " + errorMessage;
        if (view != null) {
            view.showError(uiErrorMessage);
            view.hideLoading();
            
            // 添加错误消息作为AI回复，这样用户可以在聊天界面中看到详细的错误信息
            addAiMessage("抱歉，我无法回复您的消息。错误信息：" + errorMessage);
        }
    }
    
    @Override
    public List<ChatMessage> getAllMessages() {
        return new ArrayList<>(messages);
    }
    
    /**
     * 添加消息到列表并更新UI
     * 
     * @param message 要添加的消息
     */
    private void addMessage(ChatMessage message) {
        messages.add(message);
        if (view != null) {
            view.addMessage(message);
        }
    }
    
    /**
     * 添加AI消息的便捷方法
     * 
     * @param content 消息内容
     */
    private void addAiMessage(String content) {
        ChatMessage aiMessage = ChatMessage.createAiMessage(content);
        addMessage(aiMessage);
    }
    
    /**
     * 显示错误消息
     * 
     * @param errorMessage 错误消息
     */
    private void showError(String errorMessage) {
        Log.e(TAG, errorMessage);
        if (view != null) {
            view.showError(errorMessage);
        }
    }
    
    /**
     * 检查API配置
     */
    private void checkApiConfiguration() {
        if ("HuggingFace".equals(AI_BACKEND)) {
            // 获取HuggingFace API密钥
            String apiKey = com.pocketgov.aiassitant.model.HuggingFaceConfig.getApiKey();
            
            // 如果API密钥为空，记录警告
            if (apiKey == null || apiKey.trim().isEmpty()) {
                Log.w(TAG, "警告：Hugging Face API密钥未设置。请在设置中配置有效的API密钥。");
                addAiMessage("警告：我需要一个有效的Hugging Face API密钥才能正常工作。请在设置中配置API密钥。");
            }
        } else if ("OpenAI".equals(AI_BACKEND)) {
            // 获取OpenAI API密钥
            String apiKey = com.pocketgov.aiassitant.model.OpenAIConfig.getApiKey();
            
            // 如果API密钥为空，记录警告
            if (apiKey == null || apiKey.trim().isEmpty()) {
                Log.w(TAG, "警告：OpenAI API密钥未设置。请在设置中配置有效的API密钥。");
                addAiMessage("警告：我需要一个有效的OpenAI API密钥才能正常工作。请在设置中配置API密钥。");
            }
        }
    }
} 