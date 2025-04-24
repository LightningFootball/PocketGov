package pocketgov.message;

import com.pocketgov.model.message.net.stun.StunClient;

import org.junit.Test;

public class StunClientTest {

    @Test
    public void testQueryPublicAddress() {
        String serverAddress = "stun.l.google.com";
        int port = 19302;
        int timeoutMs = 5000;

        StunClient client = new StunClient(serverAddress, port, timeoutMs);
        client.queryPublicAddress();

    }
}
