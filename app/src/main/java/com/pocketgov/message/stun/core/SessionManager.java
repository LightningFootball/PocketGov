package com.pocketgov.message.stun.core;

import com.pocketgov.message.stun.util.SessionInfo;

public class SessionManager {
    private SessionInfo localInfo;
    private SessionInfo remoteInfo;

    public SessionInfo getLocalInfo() {
        return localInfo;
    }
    public void setLocalInfo(SessionInfo localInfo) {
        this.localInfo = localInfo;
    }
    public SessionInfo getRemoteInfo() {
        return remoteInfo;
    }
    public void setRemoteInfo(SessionInfo remoteInfo) {
        this.remoteInfo = remoteInfo;
    }
}
