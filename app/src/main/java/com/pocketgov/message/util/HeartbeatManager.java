package com.pocketgov.message.util;

import com.pocketgov.message.net.UDPNetworkManager;




public class HeartbeatManager {

    private UDPNetworkManager network;



    public HeartbeatManager(UDPNetworkManager network) {
        this.network = network;

    }


}
