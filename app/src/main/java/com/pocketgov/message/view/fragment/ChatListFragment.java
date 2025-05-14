package com.pocketgov.message.view.fragment;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.PocketGovApp;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.utils.AuthTestDataUtil;
import com.pocketgov.message.turn.ChatContract;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.UserState;
import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.pocketgov.message.turn.util.ChatIdGenerator;
import com.pocketgov.message.view.adapter.ChatAdapter;
import com.pocketgov.storage.presenter.StoragePresenter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Fragment version of the chat list interface, supporting embedded usage in containers
 * Can replace the original ChatActivity
 * 
 * Original by:
 * @author Junling Yu @u8013765 @u8013765, Zhongwei Zhang @u7873779
 * 
 * Refined by:
 * @author Zerun Li @u8014096
 */
public class ChatListFragment extends Fragment implements ChatContract.MessageView {

    private static final String ARG_USER = "user";
    private static final String TAG = "ChatListFragment";

    private RecyclerView recyclerViewChats;
    private ChatAdapter chatAdapter;
    private ChatPresenter presenter;
    private EditText editTextChatId;
    private Button buttonGoToChat;

    private List<Chat> chatList = new ArrayList<>();
    private Authentication authentication;
    private String loginUserId;
    private User user;
    
    private OnChatSelectedListener chatSelectedListener;

    /**
     * Chat selection listener, used to notify the host Activity to open a specific chat
     */
    public interface OnChatSelectedListener {
        void onChatSelected(String chatId, User user);
    }

    /**
     * Static method to create a ChatListFragment
     * 
     * @param user Current user
     * @return ChatListFragment instance
     */
    public static ChatListFragment newInstance(User user) {
        ChatListFragment fragment = new ChatListFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_USER, user);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            user = (User) getArguments().getSerializable(ARG_USER);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat_list, container, false);

        editTextChatId = view.findViewById(R.id.editTextChatId);
        buttonGoToChat = view.findViewById(R.id.buttonGoToChat);

        // Bind chat list UI
        recyclerViewChats = view.findViewById(R.id.recyclerViewChats);
        recyclerViewChats.setLayoutManager(new LinearLayoutManager(getContext()));

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        StoragePresenter storagePresenter = ((PocketGovApp) requireActivity().getApplicationContext()).getStoragePresenterInstance();

        // Ensure test data is written to storage first
        AuthTestDataUtil.initializeTestData(storagePresenter);

        // Instantiate Authentication model, passing StorageContract implementation
        authentication = new Authentication(storagePresenter);

        if (user != null) {
            loginUserId = user.getUsername();
        } else {
            // Show error
            Toast.makeText(requireContext(), "Invalid user information, please login again", Toast.LENGTH_SHORT).show();
            return;
        }

        // Set adapter and click listener to enter chat
        chatAdapter = new ChatAdapter(chatList, chat -> {
            if (chatSelectedListener != null) {
                chatSelectedListener.onChatSelected(chat.getChatId(), user);
            }
        });
        recyclerViewChats.setAdapter(chatAdapter);

        buttonGoToChat.setOnClickListener(v -> {
            String receiverId = editTextChatId.getText().toString().trim();
            if (authentication != null) {
                if (authentication.findUserByUsername(receiverId).equals(Optional.empty())) {
                    Toast.makeText(requireContext(), "Invalid username", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            if (receiverId.equals(loginUserId)) {
                Toast.makeText(requireContext(), "Invalid username", Toast.LENGTH_SHORT).show();
                return;
            }

            String chatId = receiverId.compareTo(loginUserId) < 0 ? receiverId + "_" + loginUserId : loginUserId + "_" + receiverId;
            Log.d(TAG, "Chat ID: " + chatId);
            if (!chatId.isEmpty() && chatSelectedListener != null) {
                chatSelectedListener.onChatSelected(chatId, user);
            } else {
                Toast.makeText(requireContext(), "Invalid username", Toast.LENGTH_SHORT).show();
            }
        });

        // Initialize presenter and load chat rooms
        presenter = new ChatPresenter(this, loginUserId);
        presenter.loadInitialChats(); // Get initial chat list
        presenter.initialize(); // Start real-time message listener
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            chatSelectedListener = (OnChatSelectedListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context + " must implement OnChatSelectedListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        chatSelectedListener = null;
    }

    // Display the complete chat list
    @Override
    public void showChatList(List<Chat> chats) {
        chatList.clear();
        chatList.addAll(chats);
        chatAdapter.updateChatList(chats);
    }

    // Update a single chat item (e.g., last message or unread count change)
    @Override
    public void updateChat(Chat chat) {
        chatAdapter.updateChat(chat);
    }

    // Not used on this screen (chat list)
    @Override
    public void showMessageList(List<Message> messages) {}
    @Override
    public void addMessage(Message message) {}

    // Report current screen type to presenter
    @Override
    public UserState getUserState() {
        return UserState.Chatview;
    }

    // Error display
    @Override
    public void showError(String error) {
        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
    }

    // Loading indicators not used here
    @Override
    public void showLoading() {}
    @Override
    public void hideLoading() {}

    // Clean up presenter to avoid memory leaks
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (presenter != null) {
            presenter.detachView();
        }
    }
} 