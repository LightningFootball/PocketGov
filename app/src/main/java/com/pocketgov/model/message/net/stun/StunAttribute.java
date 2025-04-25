package com.pocketgov.model.message.net.stun;

import java.nio.ByteBuffer;
/**
 * This is an abstract class representing a STUN attribute.
 * It is used to decode the attribute from a ByteBuffer.
 *
 * @author Zhongwei Zhang
 */
abstract class StunAttribute {
    protected int type;
    protected int length;
    protected byte[] value;

    public abstract void decode(ByteBuffer buffer) throws Exception;


}