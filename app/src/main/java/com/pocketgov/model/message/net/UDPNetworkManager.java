package com.pocketgov.model.message.net;

import com.pocketgov.model.message.listener.MessageListener;
import com.pocketgov.model.message.util.SessionInfo;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;


public class UDPNetworkManager {

    private DatagramSocket socket;

    private InetAddress remoteAddress;
    private int remotePort;
    private MessageListener listener;
    private volatile boolean isRunning;


    public void getPublicAddressAndPort(SessionInfo sessionInfo) throws UnknownHostException {
        this.remoteAddress = InetAddress.getByName(sessionInfo.getIp());
        this.remotePort = sessionInfo.getPort();

    }

    //    public void startListening() throws SocketException {
//        socket = new DatagramSocket(port);
//        isRunning = true;
//        new Thread(this::receiveLoop).start();
//    }

//    private void receiveLoop() {
//        byte[] buffer = new byte[1500];
//        while (isRunning) {
//            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
//            socket.receive(packet);
//            listener.onMessageReceived(packet.getData(), packet.getAddress(), packet.getPort());
//        }
//    }
//
//    public void sendData(InetAddress target, int port, byte[] data) {
//        DatagramPacket packet = new DatagramPacket(data, data.length, target, port);
//        socket.send(packet);
//    }
public void startPeerConnection(SessionInfo sessionInfo) throws SocketException {
    socket = new DatagramSocket(sessionInfo.getPort());
    isRunning = true;


    String synMessage = "SYN:" + sessionInfo.getSessionId();
    byte[] data = synMessage.getBytes();

    try {
        InetAddress targetAddress = InetAddress.getByName(sessionInfo.getIp());
        DatagramPacket packet = new DatagramPacket(data, data.length, targetAddress, sessionInfo.getPort());
        socket.send(packet); // Send the SYN message to the target address and port
    } catch (Exception e) {
        e.printStackTrace();
    }
}
public void responsePeerConnection(SessionInfo sessionInfo) throws SocketException {
    socket = new DatagramSocket(sessionInfo.getPort());
    isRunning = true;

    String synAckMessage = "SYN-ACK:" + sessionInfo.getSessionId();
    byte[] data = synAckMessage.getBytes();

    try {
        InetAddress targetAddress = InetAddress.getByName(sessionInfo.getIp());
        DatagramPacket packet = new DatagramPacket(data, data.length, targetAddress, sessionInfo.getPort());
        socket.send(packet); // Send the SYN-ACK message to the target address and port
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    public void stop() {
        isRunning = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    public void setListener(MessageListener listener) {
        this.listener = listener;
}

    public int getRemotePort() {
        return remotePort;
    }
    public void setRemotePort(int remotePort) {
        this.remotePort = remotePort;
    }
    public InetAddress getRemoteAddress() {
        return remoteAddress;
    }
    public void setRemoteAddress(InetAddress remoteAddress) {
        this.remoteAddress = remoteAddress;
    }
}