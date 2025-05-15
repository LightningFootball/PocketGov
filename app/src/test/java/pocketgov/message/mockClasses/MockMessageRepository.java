package pocketgov.message.mockClasses;

import com.pocketgov.message.turn.model.callback.ChatListCallback;
import com.pocketgov.message.turn.model.callback.MessageCallback;
import com.pocketgov.message.turn.model.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;
import com.pocketgov.message.turn.model.repository.IMessageRepository;
import com.pocketgov.message.turn.model.network.IMessageReceiveService;
import com.pocketgov.message.turn.util.ChatIdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Mock implementation of the IMessageRepository interface for testing purposes.
 *
 * @author Zhongwei Zhang @u7873779
 */
public class MockMessageRepository implements IMessageRepository {
    private String chatId = ChatIdGenerator.generateChatId("user2","user1");

    private List<Chat> chats = new ArrayList<>();
    private List<Message> messages = new ArrayList<>();
    private int messageLength = 0;
    private int chatLength = 0;
    private String loginUserId ;
    private Message responseMessage ;
    private IMessageReceiveService messageReceiveService;
    public MockMessageRepository(String loginUserId, IMessageReceiveService messageReceiveService) {
        this.loginUserId = loginUserId;
        this.messageReceiveService = messageReceiveService;

    }
    @Override
    public boolean sendMessage(MessageDTO messageDTO) {
        if ("user2".equals(messageDTO.getReceiverId())) {
            Message message = new Message("messageId3", messageDTO.getContent(),chatId,messageDTO.getSenderId(),messageDTO.getReceiverId(),System.currentTimeMillis());
            messages.add(
                    new Message("messageId3",messageDTO.getContent(), chatId,messageDTO.getSenderId(),messageDTO.getReceiverId(),System.currentTimeMillis())
            );
            chats.add(
                    new Chat(chatId,System.currentTimeMillis(),messageDTO.getContent(),messageDTO.getReceiverId(),0)
            );

            System.out.println("Message sent: " + messageDTO.getContent());
            return true;
        }

        return false;
    }
    @Override
    public void loadInitialMessages(String chatId, MessageListCallback callback) {
        if(Objects.equals(chatId, this.chatId)) {
            callback.onMessageListReceived(messages);
        } else {
            callback.onError("Chat not found");
        }

    }

    @Override
    public void loadInitialChats(String userId, ChatListCallback callback) {
        if(userId.equals("user1")) {
            callback.onChatListReceived(new ArrayList<>(chats));
        } else {
            callback.onError("User not found");
        }

    }

@Override
public void onMessageReceived(MessageCallback callback) {
    if (messageLength < messages.size()) {
        callback.onMessageReceived(messages.get(messageLength));
        messageLength++;
    } else {
        System.out.println("MockMessageRepository: No new messages to receive");
    }


}

    @Override
    public void detachView() {
        System.out.println("MockMessageRepository: detachView called");
        messages.clear();
        chats.clear();
        messageLength = 0;

    }
}
