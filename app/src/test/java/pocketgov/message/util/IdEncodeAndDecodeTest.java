package pocketgov.message.util;



import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.presenter.ChatPresenter;
import com.pocketgov.message.turn.util.IdEncodeAndDecode;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
/**
 * Unit tests for {@link IdEncodeAndDecode}.
 *
 * @author Zhongwei Zhang @u7873779
 */

public class IdEncodeAndDecodeTest {

    @Test
    public void testEncode() {
        String text = "testString";
        String encoded = IdEncodeAndDecode.encode(text);
        assertEquals("dGVzdFN0cmluZw", encoded);
    }

    @Test
    public void testDecode() {
        String encoded = "dGVzdFN0cmluZw";
        String decoded = IdEncodeAndDecode.decode(encoded);
        assertEquals("testString", decoded);
    }

    @Test
    public void testEncodeMessage() {
        Message message = new Message();
        message.setReceiverId("receiver123");
        message.setSenderId("sender456");

        IdEncodeAndDecode.encodeMessage(message);

        assertEquals("cmVjZWl2ZXIxMjM", message.getReceiverId());
        assertEquals("c2VuZGVyNDU2", message.getSenderId());
    }

    @Test
    public void testDecodeMessage() {
        Message message = new Message();
        message.setReceiverId("cmVjZWl2ZXIxMjM");
        message.setSenderId("c2VuZGVyNDU2");

        IdEncodeAndDecode.decodeMessage(message);

        assertEquals("receiver123", message.getReceiverId());
        assertEquals("sender456", message.getSenderId());
    }

    @Test
    public void testEncodeMessageWithNull() {
        assertThrows(IllegalArgumentException.class, () -> IdEncodeAndDecode.encodeMessage(null));
    }

    @Test
    public void testDecodeMessageWithNull() {
        assertThrows(IllegalArgumentException.class, () -> IdEncodeAndDecode.decodeMessage(null));
    }
}