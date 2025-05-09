package com.pocketgov.aiassitant.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.aiassitant.model.ChatMessage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 适配器用于在RecyclerView中显示聊天消息
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.MessageViewHolder> {
    
    // 视图类型常量
    private static final int VIEW_TYPE_USER = 1;
    private static final int VIEW_TYPE_AI = 2;
    
    private final List<ChatMessage> messages;
    private final Context context;
    private final SimpleDateFormat timeFormat;
    
    /**
     * 创建新的ChatAdapter实例
     * 
     * @param context 上下文
     */
    public ChatAdapter(Context context) {
        this.context = context;
        this.messages = new ArrayList<>();
        this.timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    }
    
    /**
     * 添加新消息并通知视图更新
     * 
     * @param message 要添加的消息
     */
    public void addMessage(ChatMessage message) {
        this.messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }
    
    /**
     * 设置消息列表并通知数据集变化
     * 
     * @param messages 消息列表
     */
    public void setMessages(List<ChatMessage> messages) {
        this.messages.clear();
        if (messages != null) {
            this.messages.addAll(messages);
        }
        notifyDataSetChanged();
    }
    
    @Override
    public int getItemViewType(int position) {
        ChatMessage message = messages.get(position);
        return message.isUserMessage() ? VIEW_TYPE_USER : VIEW_TYPE_AI;
    }
    
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        
        // 根据消息类型选择不同的布局
        View view;
        if (viewType == VIEW_TYPE_USER) {
            view = inflater.inflate(R.layout.item_user_message, parent, false);
        } else {
            view = inflater.inflate(R.layout.item_ai_message, parent, false);
        }
        
        return new MessageViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        
        // 设置消息内容
        holder.messageTextView.setText(message.getContent());
        
        // 设置时间戳
        String formattedTime = timeFormat.format(new Date(message.getTimestamp()));
        holder.timeTextView.setText(formattedTime);
        
        // 根据消息类型设置气泡样式
        int bubbleColor;
        if (message.isUserMessage()) {
            bubbleColor = context.getResources().getColor(R.color.user_message_bg);
        } else {
            bubbleColor = context.getResources().getColor(R.color.ai_message_bg);
        }
        holder.cardView.setCardBackgroundColor(bubbleColor);
    }
    
    @Override
    public int getItemCount() {
        return messages.size();
    }
    
    /**
     * 消息ViewHolder
     */
    static class MessageViewHolder extends RecyclerView.ViewHolder {
        final TextView messageTextView;
        final TextView timeTextView;
        final CardView cardView;
        
        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageTextView = itemView.findViewById(R.id.text_message_content);
            timeTextView = itemView.findViewById(R.id.text_message_time);
            cardView = itemView.findViewById(R.id.card_message);
        }
    }
} 