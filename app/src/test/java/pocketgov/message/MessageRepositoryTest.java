package pocketgov.message;

import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.callback.MessageListCallback;
import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.model.MessageDTO;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.pocketgov.message.turn.repository.MessageRepository;
import com.pocketgov.message.turn.util.ChatIdGenerator;

import pocketgov.message.mockClasses.MockMessageReceiveService;
import pocketgov.message.mockClasses.MockRelayClient;
import pocketgov.message.util.ChatIdGeneratorTest;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for {@link MessageRepository}.
 *
 * @author Zhongwei Zhang @u7873779 @u7873779
 */
public class MessageRepositoryTest {

    private MockRelayClient mockRelayClient;
    private MockMessageReceiveService mockMessageReceiveService = new MockMessageReceiveService();
    private MessageRepository messageRepository;

    @Before
    public void setUp() {
        mockRelayClient = new MockRelayClient();
        mockMessageReceiveService =(MockMessageReceiveService) mockMessageReceiveService.create("user1");
        messageRepository = new MessageRepository(mockRelayClient, "user1", mockMessageReceiveService);
    }

    @Test
    public void testSendMessage() {
        MessageDTO messageDTO = new MessageDTO("Hello", "chatId1", "user1", "user2");
        boolean result = messageRepository.sendMessage(messageDTO);

        assertEquals(true, result);
        assertEquals(1, mockRelayClient.getSentMessages().size());
        assertEquals("Hello", mockRelayClient.getSentMessages().get(0).getContent());
    }

    @Test
    public void testLoadInitialMessages() {
        mockRelayClient.addMockMessage(
                new Message("messageId1","Hello", "chatId1", "user1", "user2", System.currentTimeMillis())
        );


        messageRepository.loadInitialMessages("chatId1", new MessageListCallback() {
            @Override
            public void onMessageListReceived(List<Message> messageList) {
                assertEquals(1, messageList.size());
                assertEquals("Hello", messageList.get(0).getContent());
            }

            @Override
            public void onError(String error) {
                throw new AssertionError("Unexpected error: " + error);
            }
        });
    }

    @Test
    public void testLoadInitialChats() {
        mockRelayClient.addMockChat(new Chat("chatId1",System.currentTimeMillis(), "Hello", "user1_user2", 0));

        messageRepository.loadInitialChats("user1", new ChatListCallback() {
            @Override
            public void onChatListReceived(List<Chat> chatList) {
                assertEquals(1, chatList.size());
                assertEquals("chatId1", chatList.get(0).getChatId());
            }

            @Override
            public void onError(String error) {
                throw new AssertionError("Unexpected error: " + error);
            }
        });
    }

    @Test
    public void testOnMessageReceived() {
        mockMessageReceiveService.simulateIncomingMessage(new Message("messageId1","Hello", "chatId1", "user1", "user2", System.currentTimeMillis()));

        messageRepository.onMessageReceived(new MessageCallback() {
            @Override
            public void onMessageReceived(Message message) {
                assertEquals("Hello", message.getContent());
            }

            @Override
            public void onError(String error) {
                throw new AssertionError("Unexpected error: " + error);
            }
        });
    }

    @Test
    public void testDetachView() {
        messageRepository.detachView();
        assertEquals(true, mockMessageReceiveService.isDestroyed());
    }
}