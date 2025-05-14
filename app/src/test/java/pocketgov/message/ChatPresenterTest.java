package pocketgov.message;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.junit.Assert.assertEquals;

import android.util.Log;

import com.pocketgov.message.turn.ChatContract;
import com.pocketgov.message.turn.callback.ChatListCallback;
import com.pocketgov.message.turn.model.Chat;

import com.pocketgov.message.turn.model.MessageRequest;

import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.pocketgov.message.turn.repository.IMessageRepository;
import com.pocketgov.search.util.LevenshteinDistanceUtil;

import org.junit.Test;
import java.util.List;
import org.junit.Before;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ChatPresenter}.
 *
 * @author Zhongwei Zhang @u7873779
 */

public class ChatPresenterTest {

    private ChatContract.MessageView mockView;
    private IMessageRepository mockRepository;
    private ChatPresenter chatPresenter;

    @Before
    public void setUp() {
        mockView = mock(ChatContract.MessageView.class);
        mockRepository = mock(IMessageRepository.class);
        chatPresenter = new ChatPresenter(mockRepository, mockView, "user1");
    }

    @Test
    public void testSendMessage_Success() {
        MessageRequest messageRequest = new MessageRequest("Hello", "user2", "chatId1");
        when(mockRepository.sendMessage(any())).thenReturn(true);

        chatPresenter.sendMessage(messageRequest);

        verify(mockView).showLoading();
        verify(mockView).hideLoading();
        verify(mockView, never()).showError(anyString());
    }

    @Test
    public void testSendMessage_Failure() {
        MessageRequest messageRequest = new MessageRequest("Hello", "user2", "chatId1");
        when(mockRepository.sendMessage(any())).thenReturn(false);

        chatPresenter.sendMessage(messageRequest);

        verify(mockView).showLoading();
        verify(mockView).hideLoading();
        verify(mockView).showError("Failed to send message");
    }

    @Test
    public void testSendMessage_EmptyReceiverId() {
        MessageRequest messageRequest = new MessageRequest("Hello", "", "chatId1");

        chatPresenter.sendMessage(messageRequest);

        verify(mockView).showError("Receiver ID is empty");
        verify(mockView, never()).showLoading();
    }

    @Test
    public void testLoadInitialChats() {
        List<Chat> mockChatList = List.of(
                new Chat("chatId1", 123456789L, "Hello", "user2", 0),
                new Chat("chatId2", 123456790L, "Hi", "user3", 0)
        );
        doAnswer(invocation -> {
            ChatListCallback callback = invocation.getArgument(1);
            callback.onChatListReceived(mockChatList);
            return null;
        }).when(mockRepository).loadInitialChats(eq("user1"), any());

        chatPresenter.loadInitialChats();

        verify(mockView).showChatList(mockChatList);
        verify(mockView, never()).showError(anyString());
    }

    @Test
    public void testLoadInitialChats_Error() {
        doAnswer(invocation -> {
            ChatListCallback callback = invocation.getArgument(1);
            callback.onError("Error loading chats");
            return null;
        }).when(mockRepository).loadInitialChats(eq("user1"), any());

        chatPresenter.loadInitialChats();

        verify(mockView).showError("Error loading chats");
        verify(mockView, never()).showChatList(any());
    }


}
