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
 * Fragment版本的聊天室列表界面，支持在容器中嵌入使用
 * 可以取代原来的ChatActivity
 * 
 * @author Junling Yu, Zhongwei Zhang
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
     * 聊天选择监听器，用于通知宿主Activity打开特定聊天
     */
    public interface OnChatSelectedListener {
        void onChatSelected(String chatId, User user);
    }

    /**
     * 创建ChatListFragment的静态方法
     * 
     * @param user 当前用户
     * @return ChatListFragment实例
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

        // 绑定聊天列表UI
        recyclerViewChats = view.findViewById(R.id.recyclerViewChats);
        recyclerViewChats.setLayoutManager(new LinearLayoutManager(getContext()));

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        StoragePresenter storagePresenter = ((PocketGovApp) requireActivity().getApplicationContext()).getStoragePresenterInstance();

        // 确保测试数据首先写入存储
        AuthTestDataUtil.initializeTestData(storagePresenter);

        // 实例化Authentication模型，传递StorageContract实现
        authentication = new Authentication(storagePresenter);

        if (user != null) {
            loginUserId = user.getUsername();
        } else {
            // 显示错误
            Toast.makeText(requireContext(), "无效的用户信息，请重新登录", Toast.LENGTH_SHORT).show();
            return;
        }

        // 设置适配器和点击监听器以进入聊天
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
                    Toast.makeText(requireContext(), "无效的用户名", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            if (receiverId.equals(loginUserId)) {
                Toast.makeText(requireContext(), "无效的用户名", Toast.LENGTH_SHORT).show();
                return;
            }

            String chatId = receiverId.compareTo(loginUserId) < 0 ? receiverId + "_" + loginUserId : loginUserId + "_" + receiverId;
            Log.d(TAG, "聊天ID: " + chatId);
            if (!chatId.isEmpty() && chatSelectedListener != null) {
                chatSelectedListener.onChatSelected(chatId, user);
            } else {
                Toast.makeText(requireContext(), "无效的用户名", Toast.LENGTH_SHORT).show();
            }
        });

        // 初始化presenter并加载聊天室
        presenter = new ChatPresenter(this, loginUserId);
        presenter.loadInitialChats(); // 获取初始聊天室列表
        presenter.initialize(); // 启动实时消息监听器
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            chatSelectedListener = (OnChatSelectedListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context + " 必须实现OnChatSelectedListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        chatSelectedListener = null;
    }

    // 显示完整的聊天列表
    @Override
    public void showChatList(List<Chat> chats) {
        chatList.clear();
        chatList.addAll(chats);
        chatAdapter.updateChatList(chats);
    }

    // 更新单个聊天项目（例如，最后一条消息或未读计数更改）
    @Override
    public void updateChat(Chat chat) {
        chatAdapter.updateChat(chat);
    }

    // 在此屏幕中未使用（聊天室列表）
    @Override
    public void showMessageList(List<Message> messages) {}
    @Override
    public void addMessage(Message message) {}

    // 向presenter报告当前屏幕类型
    @Override
    public UserState getUserState() {
        return UserState.Chatview;
    }

    // 错误显示
    @Override
    public void showError(String error) {
        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
    }

    // 这里未使用加载指示器
    @Override
    public void showLoading() {}
    @Override
    public void hideLoading() {}

    // 清理presenter以避免内存泄漏
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (presenter != null) {
            presenter.detachView();
        }
    }
} 