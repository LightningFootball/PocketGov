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
 * Adapter for displaying chat messages in a RecyclerView
 * 
 * @author Zerun Li @u8014096
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.MessageViewHolder> {
    
    // View type constants
    private static final int VIEW_TYPE_USER = 1;
    private static final int VIEW_TYPE_AI = 2;
    
    private final List<ChatMessage> messages;
    private final Context context;
    private final SimpleDateFormat timeFormat;
    
    /**
     * Creates a new ChatAdapter instance
     * 
     * @param context context
     */
    public ChatAdapter(Context context) {
        this.context = context;
        this.messages = new ArrayList<>();
        this.timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    }
    
    /**
     * Adds a new message and notifies view update
     * 
     * @param message message to add
     */
    public void addMessage(ChatMessage message) {
        this.messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }
    
    /**
     * Sets the message list and notifies data set change
     * 
     * @param messages message list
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
        
        // Select different layout based on message type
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
        
        // Set message content
        holder.messageTextView.setText(message.getContent());
        
        // Set timestamp
        String formattedTime = timeFormat.format(new Date(message.getTimestamp()));
        holder.timeTextView.setText(formattedTime);
        
        // Set bubble style based on message type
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
     * Message ViewHolder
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