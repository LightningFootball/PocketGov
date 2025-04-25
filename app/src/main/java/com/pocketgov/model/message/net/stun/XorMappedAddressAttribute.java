package com.pocketgov.model.message.net.stun;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
/**
 * This class represents the XOR Mapped Address attribute in STUN messages.
 * It is used to decode and encode the IP address and port of the client in a way that
 * obscures the actual values to prevent certain types of attacks.
 *
 * @author Zhongwei Zhang
 */
class XorMappedAddressAttribute extends StunAttribute {
    private InetAddress address;
    private int port;

    @Override
    public void decode(ByteBuffer buffer) throws UnknownHostException {
        byte family = buffer.get();
        buffer.get();


        int xorPort = buffer.getShort() & 0xFFFF;
        this.port = xorPort ^ 0x2112; // XOR with the magic cookie


        int xorAddress = buffer.getInt();
        this.address = InetAddress.getByAddress(
                ByteBuffer.allocate(4)
                        .putInt(xorAddress ^ 0x2112A442)
                        .array()
        );
        System.out.println("XOR Mapped Address: " + address.getHostAddress() + ":" + port);
    }
    public InetAddress getAddress() {
        return address;
    }
    public int getPort() {
        return port;
    }

}
