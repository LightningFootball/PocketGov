package com.pocketgov.model.message;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
/**
 * STUN XorMappedAddressAttribute class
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
        this.port = xorPort ^ (0x2112 >> 16);


        int xorAddress = buffer.getInt();
        this.address = InetAddress.getByAddress(
                ByteBuffer.allocate(4)
                        .putInt(xorAddress ^ 0x2112A442)
                        .array()
        );
    }

}
