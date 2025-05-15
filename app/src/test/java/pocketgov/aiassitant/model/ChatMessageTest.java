package pocketgov.aiassitant.model;

import com.pocketgov.aiassitant.model.ChatMessage;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for ChatMessage class
 * 
 * @author Zerun Li @u8014096
 */
@RunWith(JUnit4.class)
public class ChatMessageTest {

    @Test
    public void testCreateUserMessage() {
        // Create user message
        String content = "This is a user message";
        ChatMessage message = ChatMessage.createUserMessage(content);
        
        // Verify message type
        assertEquals(ChatMessage.MessageType.USER, message.getType());
        
        // Verify message content
        assertEquals(content, message.getContent());
        
        // Verify message ID is not null or empty
        assertTrue(message.getMessageId() != null && !message.getMessageId().isEmpty());
        
        // Verify isUserMessage method returns true
        assertTrue(message.isUserMessage());
        
        // Verify isAiMessage method returns false
        assertFalse(message.isAiMessage());
    }

    @Test
    public void testCreateAiMessage() {
        // Create AI message
        String content = "This is an AI message";
        ChatMessage message = ChatMessage.createAiMessage(content);
        
        // Verify message type
        assertEquals(ChatMessage.MessageType.AI, message.getType());
        
        // Verify message content
        assertEquals(content, message.getContent());
        
        // Verify message ID is not null or empty
        assertTrue(message.getMessageId() != null && !message.getMessageId().isEmpty());
        
        // Verify isUserMessage method returns false
        assertFalse(message.isUserMessage());
        
        // Verify isAiMessage method returns true
        assertTrue(message.isAiMessage());
    }

    @Test
    public void testCustomConstructor() {
        // Create message using custom constructor
        String messageId = "test_id";
        String content = "Test message content";
        ChatMessage.MessageType type = ChatMessage.MessageType.USER;
        long timestamp = System.currentTimeMillis();
        
        ChatMessage message = new ChatMessage(messageId, content, type, timestamp);
        
        // Verify all fields
        assertEquals(messageId, message.getMessageId());
        assertEquals(content, message.getContent());
        assertEquals(type, message.getType());
        assertEquals(timestamp, message.getTimestamp());
    }
} 