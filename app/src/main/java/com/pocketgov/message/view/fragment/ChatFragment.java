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
 * Fragment版本的聊天界面，支持在容器中嵌入使用
 * 可以取代原来的MessageActivity
 * 
 * @author Junling Yu, Zhongwei Zhang
 */
public class ChatFragment extends Fragment implements ChatContract.MessageView {

    private static final String ARG_CHAT_ID = "chatId";
    private static final String ARG_USER = "user";
    private static final String TAG = "ChatFragment";

    private RecyclerView recyclerViewMessages;
    private MessageAdapter messageAdapter;
    private EditText editTextMessage;
    private Button buttonSend;

    private ChatPresenter presenter;
    private String chatId;
    private User user;
    private Authentication authentication;
    private ChatFragmentAdapter fragmentAdapter;

    private final List<Message> messageList = new ArrayList<>();

    /**
     * 创建ChatFragment的静态方法
     * 
     * @param chatId 聊天ID
     * @param user 当前用户
     * @return ChatFragment实例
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
        if (getArguments() != null) {
            chatId = getArguments().getString(ARG_CHAT_ID);
            user = (User) getArguments().getSerializable(ARG_USER);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        // 绑定UI元素
        recyclerViewMessages = view.findViewById(R.id.recyclerViewMessages);
        editTextMessage = view.findViewById(R.id.editTextMessage);
        buttonSend = view.findViewById(R.id.buttonSend);

        // 设置RecyclerView
        messageAdapter = new MessageAdapter(messageList);
        recyclerViewMessages.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewMessages.setAdapter(messageAdapter);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (chatId == null || user == null) {
            showError("无效的聊天信息");
            return;
        }

        // 从宿主Activity获取Authentication
        if (fragmentAdapter != null) {
            authentication = fragmentAdapter.getAuthentication();
        }

        String currentUserId = user.getUsername();
        Log.d(TAG, "聊天ID: " + chatId + ", 用户ID: " + currentUserId);

        // 初始化presenter并加载消息历史
        presenter = new ChatPresenter(authentication, this, currentUserId);
        presenter.loadInitialMessages(chatId);
        presenter.initialize(); // 启用实时消息更新

        // 发送按钮逻辑
        buttonSend.setOnClickListener(v -> {
            String content = editTextMessage.getText().toString().trim();
            if (!content.isEmpty()) {
                MessageRequest messageRequest = new MessageRequest();
                messageRequest.setChatIds(chatId);
                messageRequest.setContent(content);
                messageRequest.setReceiverId(getReceiverIdFromChatId(chatId, currentUserId));
                presenter.sendMessage(messageRequest);
                editTextMessage.setText(""); // 发送后清空输入框
            }
        });
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // 尝试获取ChatFragmentAdapter实例
        if (context instanceof ChatFragmentAdapter) {
            fragmentAdapter = (ChatFragmentAdapter) context;
            authentication = fragmentAdapter.getAuthentication();
        } else {
            Log.e(TAG, "宿主Activity必须实现ChatFragmentAdapter接口");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        fragmentAdapter = null;
    }

    /**
     * 设置Authentication对象，允许在Fragment创建后注入认证信息
     * 
     * @param authentication 认证对象
     */
    public void setAuthentication(Authentication authentication) {
        this.authentication = authentication;
        if (presenter != null) {
            // 如果presenter已经创建，可能需要更新它的Authentication
            // 这取决于presenter的实现方式
        }
    }

    /**
     * 设置FragmentAdapter，允许在Fragment创建后注入Adapter
     * 
     * @param adapter ChatFragmentAdapter实例
     */
    public void setFragmentAdapter(ChatFragmentAdapter adapter) {
        this.fragmentAdapter = adapter;
        if (adapter != null) {
            this.authentication = adapter.getAuthentication();
        }
    }

    // 显示初始完整消息列表
    @Override
    public void showMessageList(List<Message> messages) {
        messageList.clear();
        messageList.addAll(messages);
        messageAdapter.updateMessages(messageList);
        recyclerViewMessages.scrollToPosition(messageList.size() - 1);
    }

    // 添加一条新消息（实时接收）
    @Override
    public void addMessage(Message message) {
        messageAdapter.addMessage(message);
        recyclerViewMessages.scrollToPosition(messageList.size() - 1);
        
        // 通知宿主Activity收到了新消息
        if (fragmentAdapter != null) {
            fragmentAdapter.onNewMessageReceived(chatId);
        }
    }

    // 在此Fragment中不使用的方法
    @Override public void showChatList(List<Chat> chats) {}
    @Override public void updateChat(Chat chat) {}

    // 加载指示器（未实现）
    @Override public void showLoading() {}
    @Override public void hideLoading() {}

    // 显示错误消息
    @Override
    public void showError(String error) {
        if (getContext() != null) {
            Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
        }
    }

    // 向presenter报告当前屏幕状态
    @Override
    public UserState getUserState() {
        UserState.Messageview.setChatId(chatId);
        return UserState.Messageview;
    }

    // 从chatId格式提取接收者ID（例如，user1_user2）
    private String getReceiverIdFromChatId(String chatId, String currentUserId) {
        String[] ids = chatId.split("_");
        if (ids.length != 2) return null;
        return ids[0].equals(currentUserId) ? ids[1] : ids[0];
    }

    // 清理presenter以避免内存泄漏
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (presenter != null) {
            UserState.Messageview.setChatId(null);
            presenter.detachView();
        }
        
        // 通知宿主Activity聊天已关闭
        if (fragmentAdapter != null) {
            fragmentAdapter.onChatClosed(chatId);
        }
    }
} 