package com.pocketgov.message.view.activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.message.turn.ChatContract;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageRequest;
import com.pocketgov.message.turn.model.UserState;
import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.pocketgov.message.view.adapter.MessageAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * This activity load and show message details page.
 *
 * @author Junling Yu @u8013765 @u8013765, Zhongwei Zhang @u7873779
 */

public class MessageActivity extends AppCompatActivity implements ChatContract.MessageView {

    private RecyclerView recyclerViewMessages;
    private MessageAdapter messageAdapter;
    private EditText editTextMessage;
    private Button buttonSend;

    private ChatPresenter presenter;
    private String chatId;
    private Authentication authentication;

    private final List<Message> messageList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message);

        // Bind UI elements
        recyclerViewMessages = findViewById(R.id.recyclerViewMessages);
        editTextMessage = findViewById(R.id.editTextMessage);
        buttonSend = findViewById(R.id.buttonSend);

        // Set up RecyclerView
        messageAdapter = new MessageAdapter(messageList);
        recyclerViewMessages.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewMessages.setAdapter(messageAdapter);

        // Get chat parameters from intent
        chatId = getIntent().getStringExtra("chatId");
        Log.d("MessageActivity", "Chat ID: " + chatId);
        User user = (User) getIntent().getSerializableExtra("user");
        authentication = (Authentication) getIntent().getSerializableExtra("auth");
        String currentUserId = user.getUsername();

        // Initialize presenter and load message history
        presenter = new ChatPresenter(authentication, this, currentUserId);
        presenter.loadInitialMessages(chatId);
        presenter.initialize(); // Enable real-time message updates

        // Send button logic
        buttonSend.setOnClickListener(v -> {
            String content = editTextMessage.getText().toString().trim();
            if (!content.isEmpty()) {
                MessageRequest messageRequest = new MessageRequest();
                messageRequest.setChatIds(chatId);
                messageRequest.setContent(content);
                messageRequest.setReceiverId(getReceiverIdFromChatId(chatId, currentUserId));
                presenter.sendMessage(messageRequest);
                editTextMessage.setText(""); // Clear input after sending
            }
        });
    }

    // Show initial full message list
    @Override
    public void showMessageList(List<Message> messages) {
        messageList.clear();
        messageList.addAll(messages);
        messageAdapter.updateMessages(messageList);
        recyclerViewMessages.scrollToPosition(messageList.size() - 1);
    }

    // Not used in this screen
    @Override public void showChatList(List<Chat> chats) {}
    @Override public void updateChat(Chat chat) {}

    // Append a new message in real-time
    @Override
    public void addMessage(Message message) {
//        messageList.add(message);
        messageAdapter.addMessage(message);
        recyclerViewMessages.scrollToPosition(messageList.size() - 1);
    }

    // Loading indicators (not implemented)
    @Override public void showLoading() {}
    @Override public void hideLoading() {}

    // Display error messages
    @Override
    public void showError(String error) {
        Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
    }

    // Report current screen state to presenter
    @Override
    public UserState getUserState() {
        UserState.Messageview.setChatId(chatId);
        return UserState.Messageview;
    }

    // Extract receiver ID from chatId format (e.g., user1_user2)
    private String getReceiverIdFromChatId(String chatId, String currentUserId) {
        String[] ids = chatId.split("_");
        if (ids.length != 2) return null;
        return ids[0].equals(currentUserId) ? ids[1] : ids[0];
    }

    // Clean up presenter
    @Override
    protected void onDestroy() {
        super.onDestroy();
        UserState.Messageview.setChatId(null);
        presenter.detachView();
    }
}
