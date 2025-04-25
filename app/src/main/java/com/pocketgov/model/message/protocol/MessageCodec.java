package com.pocketgov.model.message.protocol;

import java.nio.ByteBuffer;
import java.util.Arrays;


public class MessageCodec {

    public static byte[] encode(P2PMessage msg) {
        ByteBuffer buf = ByteBuffer.allocate(1024);
        buf.put((byte) msg.getType().ordinal());
        buf.put(msg.getSessionId().getBytes());
        buf.putShort((short) msg.getPayload().length);
        buf.put(msg.getPayload());
        return Arrays.copyOf(buf.array(), buf.position());
    }

    public static P2PMessage decode(byte[] data) {
        ByteBuffer buf = ByteBuffer.wrap(data);
        P2PMessage msg = new P2PMessage();
        msg.setType(P2PMessage.Type.values()[buf.get()]);
        byte[] sessionBytes = new byte[36];
        buf.get(sessionBytes);
        msg.setSessionId(new String(sessionBytes).trim());
        short payloadLen = buf.getShort();
        byte[] payload = new byte[payloadLen];
        buf.get(payload);
        msg.setPayload(payload);
        return msg;
    }
}
