package com.pocketgov.model.message.net.stun;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * This class represent a  STUN Client which can send a STUN request to a STUN server and query the public address
 *
 *
 * @author Zhongwei Zhang
 */
public class StunClient {
    private String serverAddress;//Stun server address
    private int port;//Stun server port
    private int timeoutMs;
    private InetAddress publicAddress;//Public address
    private int publicPort;//Public port

    public StunClient(String serverAddress, int port, int timeoutMs) {
        this.serverAddress = serverAddress;
        this.port = port;
        this.timeoutMs = timeoutMs;
    }

    public void queryPublicAddress() {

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
            XorMappedAddressAttribute attr = (XorMappedAddressAttribute) message.getAttributes().get(0);
            this.publicAddress = attr.getAddress();
            this.publicPort = attr.getPort();
            System.out.println("Public Address: " + publicAddress.getHostAddress() + ":" + publicPort);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }


    /**
     * This method receives the response from the STUN server.
     *
     * @param socket The DatagramSocket to receive the response.
     * @return The byte array containing the response data.
     * @throws IOException If an I/O error occurs.
     */
    public byte[] receiveResponse(DatagramSocket socket) throws IOException {

        byte[] buffer = new byte[512];
        DatagramPacket response = new DatagramPacket(buffer, buffer.length);
        socket.receive(response);

        byte[] responseData = Arrays.copyOf(response.getData(), response.getLength());
        System.out.println("Received response: " + Arrays.toString(responseData));
        return buffer;
    }

    public InetAddress getPublicAddress() {
        return publicAddress;
    }
    public int getPublicPort() {
        return publicPort;
    }






}