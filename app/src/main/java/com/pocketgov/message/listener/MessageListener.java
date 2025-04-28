package com.pocketgov.message.listener;

import java.net.InetAddress;

public interface MessageListener {
    void onMessageReceived(byte[] data, InetAddress address, int port);
}
