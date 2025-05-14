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
 * AI Assistant chat interface Activity
 * 
 * @author Zerun Li @u8014096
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
        
        // Get StoragePresenter instance
        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
        
        // Initialize HuggingFace configuration
        initializeHuggingFaceConfig(storagePresenter);
        
        // Initialize OpenAI configuration
        initializeOpenAIConfig(storagePresenter);
        
        // Initialize views
        initViews();
        
        // Initialize Presenter
        presenter = new AiAssistantPresenter();
        presenter.attachView(this);
        
        // Handle incoming context data
        handleIntent(getIntent());
    }
    
    /**
     * Initialize HuggingFace API configuration
     * Uses background thread to avoid blocking UI thread
     * 
     * @param storagePresenter Storage middleware Presenter
     */
    private void initializeHuggingFaceConfig(StoragePresenter storagePresenter) {
        // First initialize SharedPreferences configuration
        HuggingFaceConfig.initialize(getApplicationContext());
        
        // Immediately update SharedPreferences with default configuration
        HuggingFaceConfig.updateConfiguration(
            HuggingFaceConfigUtil.DEFAULT_API_URL,
            HuggingFaceConfigUtil.DEFAULT_API_KEY,
            HuggingFaceConfigUtil.DEFAULT_MODEL_ID,
            HuggingFaceConfigUtil.DEFAULT_MAX_LENGTH,
            (float) HuggingFaceConfigUtil.DEFAULT_TEMPERATURE
        );
        
        // Use background thread to initialize config file
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // Initialize HuggingFace config file
            boolean success = HuggingFaceConfigUtil.initializeHuggingFaceConfig(storagePresenter);
            
            // Update on UI thread
            runOnUiThread(() -> {
                if (!success) {
                    showError("Failed to initialize HuggingFace configuration, will use default config");
                }
            });
        });
    }
    
    /**
     * Initialize OpenAI API configuration
     * Uses background thread to avoid blocking UI thread
     * 
     * @param storagePresenter Storage middleware Presenter
     */
    private void initializeOpenAIConfig(StoragePresenter storagePresenter) {
        // First initialize SharedPreferences configuration
        OpenAIConfig.initialize(getApplicationContext());
        
        // Immediately update SharedPreferences with default configuration
        OpenAIConfig.updateConfiguration(
            OpenAIConfigUtil.DEFAULT_API_URL,
            OpenAIConfigUtil.DEFAULT_API_KEY,
            OpenAIConfigUtil.DEFAULT_MODEL_ID,
            OpenAIConfigUtil.DEFAULT_MAX_TOKENS,
            (float) OpenAIConfigUtil.DEFAULT_TEMPERATURE
        );
        
        // Use background thread to initialize config file
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // Initialize OpenAI config file
            boolean success = OpenAIConfigUtil.initializeOpenAIConfig(storagePresenter);
            
            // Update on UI thread
            runOnUiThread(() -> {
                if (!success) {
                    showError("Failed to initialize OpenAI configuration, will use default config");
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
     * Initialize view components
     */
    private void initViews() {
        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        // Initialize RecyclerView
        recyclerMessages = findViewById(R.id.recycler_messages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // Display from bottom
        recyclerMessages.setLayoutManager(layoutManager);
        
        // Initialize adapter
        chatAdapter = new ChatAdapter(this);
        recyclerMessages.setAdapter(chatAdapter);
        
        // Initialize input area
        editMessage = findViewById(R.id.edit_message);
        buttonSend = findViewById(R.id.button_send);
        progressLoading = findViewById(R.id.progress_loading);
        
        // Set send button click event
        buttonSend.setOnClickListener(v -> {
            String message = editMessage.getText().toString().trim();
            if (!TextUtils.isEmpty(message)) {
                presenter.sendUserMessage(message);
            }
        });
        
        // Monitor input box content changes, control send button visibility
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
     * Handle incoming Intent
     * 
     * @param intent Incoming Intent
     */
    private void handleIntent(Intent intent) {
        if (intent != null && intent.hasExtra(EXTRA_CONTEXT_JSON)) {
            String contextIdentifier = intent.getStringExtra(EXTRA_CONTEXT_JSON);
            
            // If it's a passport data identifier
            if ("user_passport_collection".equals(contextIdentifier)) {
                // Get storage middleware
                StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
                
                // Use same UUID as Passport module
                UUID passportListUuid = IdGenerator.generateNameBasedUuid("user_passport_collection");
                
                // Use background thread to read data
                ExecutorService executor = Executors.newSingleThreadExecutor();
                executor.execute(() -> {
                    try {
                        // Create read request
                        StorageRequest<String> readRequest = new StorageRequest.Builder<String>()
                                .operationType(OperationType.READ)
                                .storageType(StorageType.STRUCTURED)
                                .uuid(passportListUuid)
                                .classType(PASSPORT_LIST_TYPE)
                                .build();
                                
                        // Execute read request
                        StorageResponse<List<PassportInfo>> readResponse = storagePresenter.executeRequest(readRequest);
                        
                        if (readResponse.isSuccess() && readResponse.getData() != null) {
                            Gson gson = new Gson();
                            String passportJson = gson.toJson(readResponse.getData());
                            
                            // Initialize chat on UI thread
                            runOnUiThread(() -> {
                                presenter.initChat(passportJson);
                            });
                        } else {
                            // Read failed
                            runOnUiThread(() -> {
                                showError("Unable to read passport data: " + (readResponse.getMessage() != null ? readResponse.getMessage() : "Unknown error"));
                            });
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading passport data", e);
                        runOnUiThread(() -> {
                            showError("Error reading passport data: " + e.getMessage());
                        });
                    }
                });
            } else {
                // If it's regular JSON data, use directly
                try {
                    // Validate JSON format
                    new JSONObject(contextIdentifier);
                    
                    // Initialize chat
                    presenter.initChat(contextIdentifier);
                } catch (JSONException e) {
                    showError("Invalid context data format");
                }
            }
        }
    }
    
    /**
     * Scroll to bottom of list
     */
    private void scrollToBottom() {
        recyclerMessages.post(() -> {
            int itemCount = chatAdapter.getItemCount();
            if (itemCount > 0) {
                recyclerMessages.smoothScrollToPosition(itemCount - 1);
            }
        });
    }
    
    // -------- AiassitantContract.View interface implementation --------
    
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