package cn.geekcity.xiot.xcp.netty.device.client.impl;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Util;
import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.xcp.common.authentication.XcpAuthenticationType;
import cn.geekcity.xiot.xcp.netty.device.client.XcpClientCipher;
import cn.geekcity.xiot.xcp.netty.device.server.XcpLTSKGetter;

/**
 * XcpClientCipherImpl
 */
public class XcpClientCipherImpl implements XcpClientCipher {

    private final XcpAuthenticationType authentication;
    private final XcpLTSKGetter getter;
    private final byte[] serverLtpk;
    private String deviceId;
    private DeviceType deviceType;

    /**
     * construct client cipher
     * @param deviceId device id
     * @param getter device ltsk getter
     * @param serverLtpk ltpk for server
     */
    public XcpClientCipherImpl(String deviceId, XcpLTSKGetter getter, byte[] serverLtpk) {
        this.authentication = XcpAuthenticationType.DEVICE_ID;
        this.deviceId = deviceId;
        this.getter = getter;
        this.serverLtpk = serverLtpk;
    }

    /**
     * construct client cipher
     * @param deviceType device type
     * @param getter device ltsk getter
     * @param serverLtpk ltpk for server
     */
    public XcpClientCipherImpl(DeviceType deviceType, XcpLTSKGetter getter, byte[] serverLtpk) {
        this.authentication = XcpAuthenticationType.DEVICE_TYPE;
        this.deviceType = deviceType;
        this.getter = getter;
        this.serverLtpk = serverLtpk;
    }

    @Override
    public XcpAuthenticationType getAuthenticationType() {
        return authentication;
    }

    @Override
    public byte[] sign(byte[] info) {
        switch (authentication) {
            case DEVICE_ID:
                return sign(getter.getKeypair(deviceId), info);

            case DEVICE_TYPE:
                return sign(getter.getKeypair(deviceType), info);

            default:
                throw new IllegalArgumentException("authentication type not supported: " + authentication);
        }
    }

    private byte[] sign(Ed25519Keypair keyPair, byte[] info) {
        return Ed25519Util.sign(keyPair.getPrivateKey(), info);
    }

    @Override
    public boolean verify(byte[] info, byte[] signature) {
        return Ed25519Util.verify(serverLtpk, info, signature);
    }
}