package com.pocketgov.model.message.util;

import com.pocketgov.model.message.net.UDPNetworkManager;




public class HeartbeatManager {

    private UDPNetworkManager network;



    public HeartbeatManager(UDPNetworkManager network) {
        this.network = network;

    }


}
