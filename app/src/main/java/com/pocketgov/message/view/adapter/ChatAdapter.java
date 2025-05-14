package com.pocketgov.message.view.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;
import com.pocketgov.R;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.storage.presenter.StoragePresenter;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * This adapter load and show chat room list in the chat room page
 * @author Junling Yu @u8013765
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private List<Chat> chatList;
    private OnChatClickListener listener;
    private Authentication authentication;
    private StoragePresenter storagePresenter;
    private String currentUserId;
    private Context context;
    
    // 缓存用户头像，避免重复加载
    private Map<String, Bitmap> avatarCache = new HashMap<>();

    // Listener interface for item click events
    public interface OnChatClickListener {
        void onChatClicked(Chat chat);
    }

    public ChatAdapter(List<Chat> chatList, OnChatClickListener listener, Authentication authentication, 
                      StoragePresenter storagePresenter, String currentUserId, Context context) {
        this.chatList = chatList;
        this.listener = listener;
        this.authentication = authentication;
        this.storagePresenter = storagePresenter;
        this.currentUserId = currentUserId;
        this.context = context;
    }

    // Replace the entire chat list
    public void updateChatList(List<Chat> chats) {
        this.chatList = chats;
        notifyDataSetChanged();
    }

    // Update or insert a single chat (e.g., after new message)
    public void updateChat(Chat chat) {
        for (int i = 0; i < chatList.size(); i++) {
            if (chatList.get(i).getChatId().equals(chat.getChatId())) {
                chatList.set(i, chat);
                notifyItemChanged(i);
                return;
            }
        }
        // If not found, insert at top
        chatList.add(0, chat);
        notifyItemInserted(0);
    }

    // Holds views for each chat item
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView imageViewAvatar;
        TextView textViewUsername;
        TextView textViewTime;
        TextView textViewSummary;
        TextView textViewUnreadCount;

        public ViewHolder(View itemView) {
            super(itemView);
            imageViewAvatar = itemView.findViewById(R.id.imageViewAvatar);
            textViewUsername = itemView.findViewById(R.id.textViewUsername);
            textViewTime = itemView.findViewById(R.id.textViewTime);
            textViewSummary = itemView.findViewById(R.id.textViewSummary);
            textViewUnreadCount = itemView.findViewById(R.id.textViewUnreadCount);
        }
    }

    // Inflate item layout and create ViewHolder
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat, parent, false);
        return new ViewHolder(view);
    }

    // Bind chat data to views
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Chat chat = chatList.get(position);
        
        // Set username
        holder.textViewUsername.setText(chat.getChatName());
        
        // Set timestamp
        holder.textViewTime.setText(formatTime(chat.getLastMessageTimestamp()));
        
        // Set message summary
        holder.textViewSummary.setText(chat.getLastMessageContent());
        
        // Set unread message count (if any)
        int unreadCount = chat.getUnreadCounts();
        if (unreadCount > 0) {
            holder.textViewUnreadCount.setVisibility(View.VISIBLE);
            holder.textViewUnreadCount.setText(String.valueOf(unreadCount));
        } else {
            holder.textViewUnreadCount.setVisibility(View.GONE);
        }
        
        // Get the other user's ID from the chat ID
        String otherUserId = getOtherUserIdFromChatId(chat.getChatId(), currentUserId);
        
        // Load and set avatar
        loadAndSetAvatar(holder.imageViewAvatar, otherUserId);

        // Click the entire item to enter the chat
        holder.itemView.setOnClickListener(v -> listener.onChatClicked(chat));
    }
    
    /**
     * 从聊天ID中获取另一个用户的ID
     * @param chatId 聊天ID，格式为user1_user2
     * @param currentUserId 当前用户ID
     * @return 另一个用户的ID
     */
    private String getOtherUserIdFromChatId(String chatId, String currentUserId) {
        String[] ids = chatId.split("_");
        if (ids.length != 2) return null;
        return ids[0].equals(currentUserId) ? ids[1] : ids[0];
    }
    
    /**
     * 加载并设置用户头像
     * @param imageView 显示头像的ImageView
     * @param userId 用户ID
     */
    private void loadAndSetAvatar(ShapeableImageView imageView, String userId) {
        if (userId == null || authentication == null) {
            // 如果无法获取用户ID或Authentication为空，显示默认头像
            imageView.setImageResource(R.drawable.avatar_default);
            return;
        }
        
        // 检查缓存中是否有此头像
        if (avatarCache.containsKey(userId)) {
            imageView.setImageBitmap(avatarCache.get(userId));
            return;
        }
        
        // 查找用户
        Optional<User> userOptional = authentication.findUserByUsername(userId);
        if (!userOptional.isPresent()) {
            // 用户不存在，显示默认头像
            imageView.setImageResource(R.drawable.avatar_default);
            return;
        }
        
        User user = userOptional.get();
        
        // 直接使用StoragePresenter获取头像流
        Optional<InputStream> photoStreamOptional = user.getUserPhotoStream(storagePresenter);
        if (photoStreamOptional.isPresent()) {
            try (InputStream inputStream = photoStreamOptional.get()) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                if (bitmap != null) {
                    // 缓存头像
                    avatarCache.put(userId, bitmap);
                    // 显示头像
                    imageView.setImageBitmap(bitmap);
                } else {
                    // 解码失败，显示默认头像
                    imageView.setImageResource(R.drawable.avatar_default);
                }
            } catch (Exception e) {
                // 加载出错，显示默认头像
                imageView.setImageResource(R.drawable.avatar_default);
            }
        } else {
            // 用户没有头像，显示默认头像
            imageView.setImageResource(R.drawable.avatar_default);
        }
    }

    // Total chat item count
    @Override
    public int getItemCount() {
        return chatList.size();
    }

    // Format timestamp to readable time string
    private String formatTime(long timestamp) {
        if (timestamp == 0) return "";
        
        // Show time only for messages from the same day, otherwise show date
        SimpleDateFormat todayFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        SimpleDateFormat otherDayFormat = new SimpleDateFormat("MM-dd", Locale.getDefault());
        
        Date messageTime = new Date(timestamp);
        Date now = new Date();
        
        // Check if the message is from the same day
        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        boolean isToday = dayFormat.format(messageTime).equals(dayFormat.format(now));
        
        return isToday ? todayFormat.format(messageTime) : otherDayFormat.format(messageTime);
    }
}
