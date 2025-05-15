package com.pocketgov.message.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.pocketgov.R;
import com.pocketgov.message.turn.model.Message;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * This Adapter load and show message data in the message page
 *
 * @author Junling Yu @u8013765 @u8013765
 * @author Zerun Li @u8014096 (Style updates)
 */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {

    // View type constants
    private static final int VIEW_TYPE_MY_MESSAGE = 1;
    private static final int VIEW_TYPE_OTHER_MESSAGE = 2;

    private List<Message> messageList;
    private final Context context;
    private final String currentUserId; // To identify user's own messages

    // Constructor to initialize message list
    public MessageAdapter(Context context, List<Message> messages, String currentUserId) {
        this.context = context;
        this.messageList = messages;
        this.currentUserId = currentUserId;
    }

    // Replace the entire message list (e.g., on load)
    public void updateMessages(List<Message> newMessages) {
        this.messageList = newMessages;
        notifyDataSetChanged();
    }

    // Append a single new message
    public void addMessage(Message message) {
        messageList.add(message);
        notifyItemInserted(messageList.size() - 1);
    }

    @Override
    public int getItemViewType(int position) {
        Message message = messageList.get(position);
        return message.getSenderId().equals(currentUserId) ? VIEW_TYPE_MY_MESSAGE : VIEW_TYPE_OTHER_MESSAGE;
    }

    // ViewHolder holds references to message views for reuse
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewContent;
        TextView textViewTimestamp;
        MaterialCardView cardView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewContent = itemView.findViewById(R.id.textViewContent);
            textViewTimestamp = itemView.findViewById(R.id.textViewTimestamp);
            cardView = itemView.findViewById(R.id.card_message);
        }
    }

    // Inflate item layout and create a ViewHolder
    @NonNull
    @Override
    public MessageAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == VIEW_TYPE_MY_MESSAGE) {
            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_message_user, parent, false);
        } else {
            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_message_other, parent, false);
        }
        return new ViewHolder(view);
    }

    // Bind message data to view components
    @Override
    public void onBindViewHolder(@NonNull MessageAdapter.ViewHolder holder, int position) {
        Message msg = messageList.get(position);
        holder.textViewContent.setText(msg.getContent());
        holder.textViewTimestamp.setText(formatTime(msg.getTimestamp()));
    }

    // Return total message count
    @Override
    public int getItemCount() {
        return messageList != null ? messageList.size() : 0;
    }

    // Format timestamp into readable HH:mm format
    private String formatTime(long timestamp) {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(timestamp));
    }
}
