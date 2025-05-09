package com.pocketgov.message.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.view.activity.AuthActivity;
import com.pocketgov.message.turn.ChatContract;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.UserState;
import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.pocketgov.message.view.adapter.ChatAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * This activity load and show Chat Room List
 * @author Junling
 */
public class ChatActivity extends AppCompatActivity implements ChatContract.MessageView {

    private RecyclerView recyclerViewChats;
    private ChatAdapter chatAdapter;
    private ChatPresenter presenter;

    private List<Chat> chatList = new ArrayList<>();
    private Authentication authentication;
    private String loginUserId;
    private User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Bind chat list UI
        recyclerViewChats = findViewById(R.id.recyclerViewChats);
        recyclerViewChats.setLayoutManager(new LinearLayoutManager(this));

        // Retrieve user data from intent
        user = (User) getIntent().getSerializableExtra("user");
        authentication = (Authentication) getIntent().getSerializableExtra("auth");
        if (user != null) {
            loginUserId = user.getUsername();
        } else {
            // relogin
            Toast.makeText(this, "Invalid user info, please login", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        // Set up adapter and click listener to enter MessageActivity
        chatAdapter = new ChatAdapter(chatList, chat -> {
            Intent intent = new Intent(ChatActivity.this, MessageActivity.class);
            intent.putExtra("chatId", chat.getChatId());
            intent.putExtra("user", user);
            intent.putExtra("auth", authentication);
            startActivity(intent);
        });
        recyclerViewChats.setAdapter(chatAdapter);

        // Initialize presenter and load chat rooms
        presenter = new ChatPresenter(authentication, this, loginUserId);
        presenter.loadInitialChats();  // Fetch initial chat room list
        presenter.initialize();        // Start real-time message listener
    }

    // Display the full chat list
    @Override
    public void showChatList(List<Chat> chats) {
        chatList.clear();
        chatList.addAll(chats);
        chatAdapter.updateChatList(chats);
    }

    // Update a single chat item (e.g., last message or unread count changed)
    @Override
    public void updateChat(Chat chat) {
        chatAdapter.updateChat(chat);
    }

    // Not used in this screen (chat room list)
    @Override public void showMessageList(List<Message> messages) {}
    @Override public void addMessage(Message message) {}

    // Return current screen type to presenter
    @Override public UserState getUserState() {
        return UserState.Chatview;
    }

    // Error display
    @Override public void showError(String error) {
        Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
    }

    // No loading indicators used here
    @Override public void showLoading() {}
    @Override public void hideLoading() {}

    // Clean up presenter to avoid memory leaks
    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.detachView();
    }
}
