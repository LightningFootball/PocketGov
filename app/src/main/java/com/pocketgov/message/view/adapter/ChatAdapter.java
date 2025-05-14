package com.pocketgov.message.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.message.turn.model.Chat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * This adapter load and show chat room list in the chat room page
 * @author Junling Yu @u8013765
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private List<Chat> chatList;
    private OnChatClickListener listener;

    // Listener interface for item click events
    public interface OnChatClickListener {
        void onChatClicked(Chat chat);
    }

    public ChatAdapter(List<Chat> chatList, OnChatClickListener listener) {
        this.chatList = chatList;
        this.listener = listener;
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
        TextView textViewUsername;
        TextView textViewTime;
        TextView textViewSummary;

        public ViewHolder(View itemView) {
            super(itemView);
            textViewUsername = itemView.findViewById(R.id.textViewUsername);
            textViewTime = itemView.findViewById(R.id.textViewTime);
            textViewSummary = itemView.findViewById(R.id.textViewSummary);
        }
    }

    // Inflate item layout and create ViewHolder
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat, parent, false);
        return new ViewHolder(view);
    }

    // Bind chat data to views
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Chat chat = chatList.get(position);
        holder.textViewUsername.setText(chat.getChatName());
        holder.textViewTime.setText(formatTime(chat.getLastMessageTimestamp()));
        holder.textViewSummary.setText(chat.getLastMessageContent());

        holder.itemView.setOnClickListener(v -> listener.onChatClicked(chat));
    }

    // Total chat item count
    @Override
    public int getItemCount() {
        return chatList.size();
    }

    // Format timestamp to readable time string
    private String formatTime(long timestamp) {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(timestamp));
    }
}
