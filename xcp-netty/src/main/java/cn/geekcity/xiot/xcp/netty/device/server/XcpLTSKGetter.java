package cn.geekcity.xiot.xcp.netty.device.server;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;

/**
 * XcpLTSKGetter
 */
public interface XcpLTSKGetter {

    /**
     * get key pair
     * @param deviceId device id
     * @return keypair
     */
    Ed25519Keypair getKeypair(String deviceId);

    /**
     * get key pair
     * @param deviceType device type
     * @return keypair
     */
    Ed25519Keypair getKeypair(DeviceType deviceType);
}
