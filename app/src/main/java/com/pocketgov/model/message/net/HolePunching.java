package com.pocketgov.model.message.net;

import com.pocketgov.model.message.net.stun.StunClient;
import com.pocketgov.model.message.util.SessionInfo;

public class HolePunching {
    StunClient stunClient;
    public SessionInfo startHolePunching() {
        String serverAddress = "stun.l.google.com";
        int port = 19302;
        int timeoutMs = 5000;

        StunClient client = new StunClient(serverAddress, port, timeoutMs);
        client.queryPublicAddress();
        String publicIp = client.getPublicAddress().getHostAddress();
        int publicPort = client.getPublicPort();
        return new SessionInfo("", "", publicIp, publicPort);
    }
}
