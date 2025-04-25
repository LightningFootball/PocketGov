package com.pocketgov.model.message.net.stun;

import java.nio.ByteBuffer;

/**
 * This is a class representing the STUN Header structure.
 * It is used to serialize and parse the STUN header.
 *
 * @author Zhongwei Zhang
 */
class StunHeader {
    private int messageType;
    private short length;
    private final int magicCookie = 0x2112A442;
    private byte[] transactionId;

    public byte[] serialize() {

        if (transactionId == null || transactionId.length != 12) {
            throw new IllegalArgumentException("Transaction ID must be a non-null byte array of length 12.");
        }

        byte[] header = new byte[20];
        ByteBuffer buffer = ByteBuffer.wrap(header);

        if (messageType < 0 || messageType > 0xFFFF) {
            throw new IllegalArgumentException("Message type must be a valid 16-bit unsigned integer.");
        }
        if (length < 0 || length > 0xFFFF) {
            throw new IllegalArgumentException("Length must be a valid 16-bit unsigned integer.");
        }

        buffer.putShort((short) messageType);
        buffer.putShort((short) length);
        buffer.putInt(magicCookie);
        buffer.put(transactionId);

        return header;


    }

    public void parse(byte[] data) {
        ByteBuffer buffer = ByteBuffer.wrap(data);
        this.messageType = buffer.getShort();
        this.length = buffer.getShort();
        int magicCookie = buffer.getInt();

        if (magicCookie != this.magicCookie) {
            throw new IllegalArgumentException("Invalid magic cookie");
        }

        this.transactionId = new byte[12];
        buffer.get(this.transactionId);

    }

    public void setMessageType(short i) {
        this.messageType = i;
    }
    public void setTransactionId(byte[] transactionId) {
        this.transactionId = transactionId;
    }
    public int getMessageType() {
        return messageType;
    }
    public byte[] getTransactionId() {
        return transactionId;
    }
}