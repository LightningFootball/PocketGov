package com.pocketgov.model.message;

import java.io.IOException;
import java.net.*;
import java.util.Arrays;

/**
 * STUN Client
 *
 * @author Zhongwei Zhang
 */
public class StunClient {
    private String serverAddress;
    private int port;
    private int timeoutMs;

    public StunClient(String serverAddress, int port, int timeoutMs) {
        this.serverAddress = serverAddress;
        this.port = port;
        this.timeoutMs = timeoutMs;
    }

    public void queryPublicAddress() {
        // 发送请求并解析响应
        StunMessage message = new StunMessage();
        byte[] requestData = message.buildBindingRequest();

        try {
            DatagramSocket socket = new DatagramSocket();
            socket.setSoTimeout(timeoutMs);

            InetAddress serverHost = InetAddress.getByName(serverAddress);
            DatagramPacket packet = new DatagramPacket(requestData, requestData.length, serverHost, port);
            socket.send(packet);

            byte[] responseData = receiveResponse(socket);
            message.parseResponse(responseData);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
    }

    public byte[] receiveResponse(DatagramSocket socket) throws IOException {

        byte[] buffer = new byte[512];
        DatagramPacket response = new DatagramPacket(buffer, buffer.length);
        socket.receive(response);

        byte[] responseData = Arrays.copyOf(response.getData(), response.getLength());
        System.out.println("Received response: " + Arrays.toString(responseData));
        return buffer;
    }



//    public void sendRequest() throws IOException {
//        StunMessage message = new StunMessage();
//        byte[] requestData = message.buildBindingRequest();
//
//        InetAddress serverHost = InetAddress.getByName(serverAddress);
//        DatagramSocket socket = new DatagramSocket();
//        DatagramPacket packet = new DatagramPacket(requestData, requestData.length, serverHost, port);
//        // 接收响应
//// StunClient 接收响应
//        byte[] buffer = new byte[512];
//        DatagramPacket response = new DatagramPacket(buffer, buffer.length);
//        DatagramSocket socket = new DatagramSocket();
//        socket.receive(response);  // 阻塞直到超时或收到数据
//
//        byte[] responseData = Arrays.copyOf(response.getData(), response.getLength());
//    }



}