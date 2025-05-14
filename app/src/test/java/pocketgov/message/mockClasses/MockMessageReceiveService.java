package pocketgov.message.mockClasses;

import com.pocketgov.message.turn.callback.MessageCallback;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.service.IMessageReceiveService;
import com.pocketgov.message.turn.util.ChatIdGenerator;

/**
 * Mock implementation of the IMessageReceiveService interface for testing purposes.
 *
 * @author Zhongwei Zhang @u7873779 @u7873779
 */
public class MockMessageReceiveService implements IMessageReceiveService {
    private String loginUserId;
    private MessageCallback messageCallback;
    private boolean isDestroyed = false;
    public MockMessageReceiveService(String loginUserId, MessageCallback messageCallback) {
        this.loginUserId = loginUserId;
        this.messageCallback = messageCallback;
    }
    public MockMessageReceiveService() {

    }

    @Override
    public IMessageReceiveService create(String chatId, MessageCallback messageCallback) {
        return new MockMessageReceiveService(chatId, messageCallback);
    }
    public IMessageReceiveService create(String chatId) {
        return new MockMessageReceiveService(chatId, null);
    }

    @Override
    public void startListening() {

    }

    @Override
    public void onDestroy() {
        isDestroyed = true;


    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public void simulateIncomingMessage(Message message) {
        if (messageCallback != null) {
            messageCallback.onMessageReceived(message);
        }
    }
}
