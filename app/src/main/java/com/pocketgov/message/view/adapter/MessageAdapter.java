package com.pocketgov.message.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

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
 */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {

    private List<Message> messageList;

    // Constructor to initialize message list
    public MessageAdapter(List<Message> messages) {
        this.messageList = messages;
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

    // ViewHolder holds references to message views for reuse
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewSender;
        TextView textViewContent;
        TextView textViewTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewSender = itemView.findViewById(R.id.textViewSender);
            textViewContent = itemView.findViewById(R.id.textViewContent);
            textViewTimestamp = itemView.findViewById(R.id.textViewTimestamp);
        }
    }

    // Inflate item layout and create a ViewHolder
    @NonNull
    @Override
    public MessageAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new ViewHolder(view);
    }

    // Bind message data to view components
    @Override
    public void onBindViewHolder(@NonNull MessageAdapter.ViewHolder holder, int position) {
        Message msg = messageList.get(position);
        holder.textViewSender.setText(msg.getSenderId());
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
