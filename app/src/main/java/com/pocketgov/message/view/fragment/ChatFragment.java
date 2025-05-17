package com.pocketgov.message.view.fragment;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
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
 * Chat interface implemented as a Fragment, supporting embedded usage in containers
 * Can replace the original MessageActivity
 * Original by:
 * @author Junling Yu @u8013765, Zhongwei Zhang @u7873779
 * Refined by:
 * @author Zerun Li @u8014096, Junling Yu @u8013765
 */
public class ChatFragment extends Fragment implements ChatContract.MessageView {

    private static final String ARG_CHAT_ID = "chatId";
    private static final String ARG_USER = "user";
    private static final String TAG = "ChatFragment";

    private RecyclerView recyclerViewMessages;
    private MessageAdapter messageAdapter;
    private TextInputEditText editTextMessage;
    private Button buttonSend;
    private TextView textViewChatTitle;

    private ChatPresenter presenter;
    private String chatId;
    private User user;
    private Authentication authentication;
    private ChatFragmentAdapter fragmentAdapter;

    private final List<Message> messageList = new ArrayList<>();

    /**
     * Static method to create a new ChatFragment instance
     * 
     * @param chatId The ID of the chat
     * @param user The current user
     * @return A new ChatFragment instance
     */
    public static ChatFragment newInstance(String chatId, User user) {
        ChatFragment fragment = new ChatFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CHAT_ID, chatId);
        args.putSerializable(ARG_USER, user);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            chatId = savedInstanceState.getString("chatId");
            user = (User) savedInstanceState.getSerializable("user");
        } else {
            chatId = getArguments().getString(ARG_CHAT_ID);
            user = (User) getArguments().getSerializable(ARG_USER);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        // Bind UI elements
        recyclerViewMessages = view.findViewById(R.id.recyclerViewMessages);
        editTextMessage = view.findViewById(R.id.editTextMessage);
        buttonSend = view.findViewById(R.id.buttonSend);
        textViewChatTitle = view.findViewById(R.id.textViewChatTitle);

        // Set RecyclerView with updated adapter
        String currentUserId = user != null ? user.getUsername() : "";
        messageAdapter = new MessageAdapter(getContext(), messageList, currentUserId);
        recyclerViewMessages.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewMessages.setAdapter(messageAdapter);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (chatId == null || user == null) {
            showError("Invalid chat information");
            return;
        }

        // Get Authentication from host activity
        if (fragmentAdapter != null) {
            authentication = fragmentAdapter.getAuthentication();
        }

        String currentUserId = user.getUsername();
        Log.d(TAG, "Chat ID: " + chatId + ", User ID: " + currentUserId);


        // Set chat title to show the other user's ID
        setChatTitle(chatId, currentUserId);
        

        // Set up the toolbar with a back button
        ImageButton buttonBack = view.findViewById(R.id.buttonBack);
        if (buttonBack != null) {
            buttonBack.setOnClickListener(v -> {
                if (fragmentAdapter != null) {
                    // Inform the host activity that the chat is closed
                    fragmentAdapter.onChatClosed(chatId);
                } else if (getActivity() != null) {
                    // Backup Plan: using popBackStack
                    getActivity().getSupportFragmentManager().popBackStack();
                }
            });
        }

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

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // Try to get ChatFragmentAdapter instance
        if (context instanceof ChatFragmentAdapter) {
            fragmentAdapter = (ChatFragmentAdapter) context;
            authentication = fragmentAdapter.getAuthentication();
        } else {
            Log.e(TAG, "Host activity must implement ChatFragmentAdapter interface");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        fragmentAdapter = null;
    }

    /**
     *
     * @param outState Bundle in which to place your saved state.
     * save state to restore information after rotation
     */
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("chatId", chatId);
        outState.putSerializable("user", user);
    }

    /**
     * Set the Authentication object, allowing injection of authentication information after Fragment creation
     * 
     * @param authentication The authentication object
     */
    public void setAuthentication(Authentication authentication) {
        this.authentication = authentication;
        // If presenter is already created, it may need to update its Authentication
        // This depends on the presenter's implementation
    }

    // Display initial complete message list
    @Override
    public void showMessageList(List<Message> messages) {
        messageList.clear();
        messageList.addAll(messages);
        messageAdapter.updateMessages(messageList);
        recyclerViewMessages.scrollToPosition(messageList.size() - 1);
    }

    // Add a new message (real-time receiving)
    @Override
    public void addMessage(Message message) {
        messageAdapter.addMessage(message);
        recyclerViewMessages.scrollToPosition(messageList.size() - 1);
        
        // Notify host Activity that a new message has been received
        if (fragmentAdapter != null) {
            fragmentAdapter.onNewMessageReceived(chatId);
        }
    }

    // Methods not used in this Fragment
    @Override public void showChatList(List<Chat> chats) {}
    @Override public void updateChat(Chat chat) {}

    // Loading indicators (not implemented)
    @Override public void showLoading() {}
    @Override public void hideLoading() {}

    // Display error message
    @Override
    public void showError(String error) {
        if (getContext() != null) {
            Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
        }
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

    // Clean up presenter to avoid memory leaks
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (presenter != null) {
            UserState.Messageview.setChatId(null);
            presenter.detachView();
        }
        
        // Notify host Activity that chat has been closed

        if (!requireActivity().isChangingConfigurations() && fragmentAdapter != null) {
            fragmentAdapter.onChatClosed(chatId);
        }
    }

    /**
     * set chat title, display target user's ID
     */
    private void setChatTitle(String chatId, String currentUserId) {
        String receiverId = getReceiverIdFromChatId(chatId, currentUserId);
        if (receiverId != null) {
            textViewChatTitle.setText(receiverId);
        } else {
            textViewChatTitle.setText(R.string.chat_title_default);
        }
    }

    public String getChatId() {
        return chatId;
    }
} 