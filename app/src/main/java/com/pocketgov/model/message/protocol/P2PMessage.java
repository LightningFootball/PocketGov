package com.pocketgov.model.message.protocol;




public class P2PMessage {




    public enum Type { HOLE_PUNCHING, APP_DATA }
    private Type type;
    private String sessionId;
    private byte[] payload;


    public Type getType() { return type; }
    public byte[] getPayload() { return payload; }
    public String getSessionId() {
        return sessionId;
    }
    public void setType(Type type) { this.type = type; }
    public void setPayload(byte[] payload) { this.payload = payload; }
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
