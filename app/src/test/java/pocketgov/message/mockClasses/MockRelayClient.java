package pocketgov.message.mockClasses;

import com.google.firebase.database.ValueEventListener;
import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.network.IRelayClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * Mock implementation of the IRelayClient interface for testing purposes.
 *
 * @author Zhongwei Zhang @u7873779 @u7873779
 */
public class MockRelayClient implements IRelayClient {
    private List<Chat> chats = new ArrayList<>();
    private List<Message> messages = new ArrayList<>();
    private List<MessageDTO> sentMessages = new ArrayList<>();

    @Override
    public boolean sendMessage(MessageDTO messageDTO) {
        sentMessages.add(messageDTO);
        return true;
    }

    @Override
    public void listenToChanges(String path, ValueEventListener listener) {
        // Mock implementation
    }

    @Override
    public void removeListener(String path, ValueEventListener listener) {
        // Mock implementation
    }

    @Override
    public void getMessagesByChatId(String chatId, MessageListCallback callback) {
        List<Message> filteredMessages = new ArrayList<>();
        for (Message message : messages) {
            if (message.getChatId().equals(chatId)) {
                filteredMessages.add(message);
            }
        }
        if (!filteredMessages.isEmpty()) {
            callback.onMessageListReceived(filteredMessages);
        } else {
            callback.onError("Chat not found");
        }
    }

    @Override
    public void getChatsByUserId(String userId, ChatListCallback callback) {
        if (!chats.isEmpty()) {
            callback.onChatListReceived(new ArrayList<>(chats));
        } else {
            callback.onError("User not found");
        }
    }

    @Override
    public void clearUnread(String chatId, String userId) {
        // Mock implementation
    }

    public void addMockChat(Chat chat) {
        chats.add(chat);
    }

    public void addMockMessage(Message message) {
        messages.add(message);
    }

    public List<MessageDTO> getSentMessages() {
        return sentMessages;
    }
}