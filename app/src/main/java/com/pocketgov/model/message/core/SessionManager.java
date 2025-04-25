package com.pocketgov.model.message.core;

import com.pocketgov.model.message.util.SessionInfo;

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
