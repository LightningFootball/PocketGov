package com.pocketgov.model.message.util;

public class SessionInfo {
    private String sessionId;
    private String userId;

    private String Ip;
    private int Port;



    public SessionInfo(String sessionId, String userId, String Ip, int Port) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.Ip = Ip;
        this.Port = Port;

    }

    // Getters and setters for the fields
    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
    public String getIp() {
        return Ip;
    }
    public void setIp(String Ip) {
        this.Ip = Ip;
    }
    public int getPort() {
        return Port;
    }
    public void setPort(int Port) {
        this.Port = Port;
    }

}
