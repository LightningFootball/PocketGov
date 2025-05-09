package com.pocketgov.aiassitant.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.aiassitant.AiassitantContract;
import com.pocketgov.aiassitant.model.ChatMessage;
import com.pocketgov.aiassitant.model.HuggingFaceConfig;
import com.pocketgov.aiassitant.model.OpenAIConfig;
import com.pocketgov.aiassitant.presenter.AiAssistantPresenter;
import com.pocketgov.aiassitant.util.HuggingFaceConfigUtil;
import com.pocketgov.aiassitant.util.OpenAIConfigUtil;
import com.pocketgov.aiassitant.view.adapter.ChatAdapter;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.util.IdGenerator;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AI助手聊天界面Activity
 */
public class AiAssistantActivity extends AppCompatActivity implements AiassitantContract.View {
    
    private static final String TAG = "AiAssistantActivity";
    private static final String EXTRA_CONTEXT_JSON = "extra_context_json";
    private static final Type PASSPORT_LIST_TYPE = new TypeToken<List<PassportInfo>>() {}.getType();
    
    private AiassitantContract.Presenter presenter;
    private ChatAdapter chatAdapter;
    
    private RecyclerView recyclerMessages;
    private EditText editMessage;
    private ImageButton buttonSend;
    private ProgressBar progressLoading;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_assistant);
        
        // 获取StoragePresenter实例
        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
        
        // 初始化HuggingFace配置
        initializeHuggingFaceConfig(storagePresenter);
        
        // 初始化OpenAI配置
        initializeOpenAIConfig(storagePresenter);
        
        // 初始化视图
        initViews();
        
        // 初始化Presenter
        presenter = new AiAssistantPresenter();
        presenter.attachView(this);
        
        // 处理传入的上下文数据
        handleIntent(getIntent());
    }
    
    /**
     * 初始化HuggingFace API配置
     * 使用后台线程以避免阻塞UI线程
     * 
     * @param storagePresenter Storage中间件Presenter
     */
    private void initializeHuggingFaceConfig(StoragePresenter storagePresenter) {
        // 先初始化SharedPreferences配置
        HuggingFaceConfig.initialize(getApplicationContext());
        
        // 立即用默认配置更新SharedPreferences
        HuggingFaceConfig.updateConfiguration(
            HuggingFaceConfigUtil.DEFAULT_API_URL,
            HuggingFaceConfigUtil.DEFAULT_API_KEY,
            HuggingFaceConfigUtil.DEFAULT_MODEL_ID,
            HuggingFaceConfigUtil.DEFAULT_MAX_LENGTH,
            (float) HuggingFaceConfigUtil.DEFAULT_TEMPERATURE
        );
        
        // 使用后台线程初始化配置文件
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // 初始化HuggingFace配置文件
            boolean success = HuggingFaceConfigUtil.initializeHuggingFaceConfig(storagePresenter);
            
            // 在UI线程更新
            runOnUiThread(() -> {
                if (!success) {
                    showError("初始化HuggingFace配置失败，将使用默认配置");
                }
            });
        });
    }
    
    /**
     * 初始化OpenAI API配置
     * 使用后台线程以避免阻塞UI线程
     * 
     * @param storagePresenter Storage中间件Presenter
     */
    private void initializeOpenAIConfig(StoragePresenter storagePresenter) {
        // 先初始化SharedPreferences配置
        OpenAIConfig.initialize(getApplicationContext());
        
        // 立即用默认配置更新SharedPreferences
        OpenAIConfig.updateConfiguration(
            OpenAIConfigUtil.DEFAULT_API_URL,
            OpenAIConfigUtil.DEFAULT_API_KEY,
            OpenAIConfigUtil.DEFAULT_MODEL_ID,
            OpenAIConfigUtil.DEFAULT_MAX_TOKENS,
            (float) OpenAIConfigUtil.DEFAULT_TEMPERATURE
        );
        
        // 使用后台线程初始化配置文件
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // 初始化OpenAI配置文件
            boolean success = OpenAIConfigUtil.initializeOpenAIConfig(storagePresenter);
            
            // 在UI线程更新
            runOnUiThread(() -> {
                if (!success) {
                    showError("初始化OpenAI配置失败，将使用默认配置");
                }
            });
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.detachView();
    }
    
    /**
     * 初始化视图组件
     */
    private void initViews() {
        // 设置工具栏
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        // 初始化RecyclerView
        recyclerMessages = findViewById(R.id.recycler_messages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // 从底部开始显示
        recyclerMessages.setLayoutManager(layoutManager);
        
        // 初始化适配器
        chatAdapter = new ChatAdapter(this);
        recyclerMessages.setAdapter(chatAdapter);
        
        // 初始化输入区域
        editMessage = findViewById(R.id.edit_message);
        buttonSend = findViewById(R.id.button_send);
        progressLoading = findViewById(R.id.progress_loading);
        
        // 设置发送按钮点击事件
        buttonSend.setOnClickListener(v -> {
            String message = editMessage.getText().toString().trim();
            if (!TextUtils.isEmpty(message)) {
                presenter.sendUserMessage(message);
            }
        });
        
        // 监听输入框内容变化，控制发送按钮可见性
        editMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    enableSendButton();
                } else {
                    disableSendButton();
                }
            }
            
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
    
    /**
     * 处理传入的Intent
     * 
     * @param intent 传入的Intent
     */
    private void handleIntent(Intent intent) {
        if (intent != null && intent.hasExtra(EXTRA_CONTEXT_JSON)) {
            String contextIdentifier = intent.getStringExtra(EXTRA_CONTEXT_JSON);
            
            // 如果是护照数据标识符
            if ("user_passport_collection".equals(contextIdentifier)) {
                // 获取storage中间件
                StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
                
                // 使用与Passport模块相同的UUID
                UUID passportListUuid = IdGenerator.generateNameBasedUuid("user_passport_collection");
                
                // 使用后台线程读取数据
                ExecutorService executor = Executors.newSingleThreadExecutor();
                executor.execute(() -> {
                    try {
                        // 创建读取请求
                        StorageRequest<String> readRequest = new StorageRequest.Builder<String>()
                                .operationType(OperationType.READ)
                                .storageType(StorageType.STRUCTURED)
                                .uuid(passportListUuid)
                                .classType(PASSPORT_LIST_TYPE)
                                .build();
                                
                        // 执行读取请求
                        StorageResponse<List<PassportInfo>> readResponse = storagePresenter.executeRequest(readRequest);
                        
                        if (readResponse.isSuccess() && readResponse.getData() != null) {
                            Gson gson = new Gson();
                            String passportJson = gson.toJson(readResponse.getData());
                            
                            // 在UI线程初始化聊天
                            runOnUiThread(() -> {
                                presenter.initChat(passportJson);
                            });
                        } else {
                            // 读取失败
                            runOnUiThread(() -> {
                                showError("无法读取护照数据: " + (readResponse.getMessage() != null ? readResponse.getMessage() : "未知错误"));
                            });
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "读取护照数据时出错", e);
                        runOnUiThread(() -> {
                            showError("读取护照数据时出错: " + e.getMessage());
                        });
                    }
                });
            } else {
                // 如果是普通JSON数据，直接使用
                try {
                    // 验证JSON格式是否正确
                    new JSONObject(contextIdentifier);
                    
                    // 初始化聊天
                    presenter.initChat(contextIdentifier);
                } catch (JSONException e) {
                    showError("无效的上下文数据格式");
                }
            }
        }
    }
    
    /**
     * 滚动到列表底部
     */
    private void scrollToBottom() {
        recyclerMessages.post(() -> {
            int itemCount = chatAdapter.getItemCount();
            if (itemCount > 0) {
                recyclerMessages.smoothScrollToPosition(itemCount - 1);
            }
        });
    }
    
    // -------- AiassitantContract.View接口实现 --------
    
    @Override
    public void displayMessages(List<ChatMessage> messages) {
        chatAdapter.setMessages(messages);
        scrollToBottom();
    }
    
    @Override
    public void addMessage(ChatMessage message) {
        chatAdapter.addMessage(message);
        scrollToBottom();
    }
    
    @Override
    public void showLoading() {
        progressLoading.setVisibility(View.VISIBLE);
    }
    
    @Override
    public void hideLoading() {
        progressLoading.setVisibility(View.GONE);
    }
    
    @Override
    public void showError(String errorMessage) {
        Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void clearInput() {
        editMessage.setText("");
    }
    
    @Override
    public void enableSendButton() {
        buttonSend.setVisibility(View.VISIBLE);
    }
    
    @Override
    public void disableSendButton() {
        buttonSend.setVisibility(View.GONE);
    }
} 