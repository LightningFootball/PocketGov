package pocketgov.message.util;




import org.junit.Test;

import static org.junit.Assert.assertEquals;

import static org.junit.Assert.assertThrows;

import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.pocketgov.message.turn.util.ChatIdGenerator;

import java.util.Base64;

/**
 * Unit tests for {@link ChatIdGenerator}.
 *
 * @author Zhongwei Zhang @u7873779
 */
public class ChatIdGeneratorTest {

        @Test
        public void testGenerateChatId() {
            String userId1 = "userA";
            String userId2 = "userB";
            String expected = ChatIdGenerator.encodeChatId("userA_userB");
            assertEquals(expected, ChatIdGenerator.generateChatId(userId1, userId2));
        }

        @Test
        public void testGenerateChatIdWithNull() {
            assertThrows(IllegalArgumentException.class, () -> ChatIdGenerator.generateChatId(null, "userB"));
            assertThrows(IllegalArgumentException.class, () -> ChatIdGenerator.generateChatId("userA", null));
        }

        @Test
        public void testDecodeChatId() {
            String chatId = ChatIdGenerator.encodeChatId("userA_userB");
            String expected = "userA_userB";
            assertEquals(expected, ChatIdGenerator.decodeChatId(chatId));
        }

        @Test
        public void testDecodeChatIdWithNull() {
            assertThrows(IllegalArgumentException.class, () -> ChatIdGenerator.decodeChatId(null));
        }

        @Test
        public void testEncodeChatId() {
            String chatId = "userA_userB";
            String expected = Base64.getUrlEncoder().withoutPadding().encodeToString(chatId.getBytes());
            assertEquals(expected, ChatIdGenerator.encodeChatId(chatId));
        }

        @Test
        public void testEncodeChatIdWithNull() {
            assertThrows(IllegalArgumentException.class, () -> ChatIdGenerator.encodeChatId(null));
        }



}