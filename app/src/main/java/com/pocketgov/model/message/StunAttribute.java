package com.pocketgov.model.message;

import java.nio.ByteBuffer;
/**
 * STUN Attribute class
 *
 * @author Zhongwei Zhang
 */
abstract class StunAttribute {
    protected int type;
    protected int length;
    protected byte[] value;

    public abstract void decode(ByteBuffer buffer) throws Exception;


}