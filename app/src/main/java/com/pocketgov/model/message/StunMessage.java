package com.pocketgov.model.message;

import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.List;
/**
 * STUN Message class
 *
 * @author Zhongwei Zhang
 */
class StunMessage {
    private StunHeader header;
    private List<StunAttribute> attributes;
    private short messageType;

    public byte[] buildBindingRequest() {
        // Construct the BINDING REQUEST message byte stream
        StunHeader header = new StunHeader();
        header.setMessageType((short) 0x0001);  // Binding Request type
        header.setTransactionId(generateTransactionId());  // Generate a random 12-byte Transaction ID
        return header.serialize();  // Serialize the header to byte array
    }

    private byte[] generateTransactionId() {
        byte[] transactionId = new byte[12];
        SecureRandom random = new SecureRandom();
        random.nextBytes(transactionId);
        return transactionId;
    }

    public void parseResponse(byte[] data) throws UnknownHostException {
        header.parse(data);


        ByteBuffer buffer = ByteBuffer.wrap(data);
        this.messageType = buffer.getShort();
        if (messageType != 0x0101) {  // check if it is Binding Response
            throw new IllegalArgumentException("Invalid response type");
        }

        buffer.position(20);

        while (buffer.remaining() > 4) {
            short attrType = buffer.getShort();
            short attrLength = buffer.getShort();

            if (attrType == 0x0020) {  // XOR-MAPPED-ADDRESS
                XorMappedAddressAttribute attr = new XorMappedAddressAttribute();
                attr.decode(buffer);
                attributes.add(attr);
            } else {
                buffer.position(buffer.position() + attrLength);
            }
        }
    }
}

