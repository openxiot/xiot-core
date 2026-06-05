package cn.geekcity.xiot.xcp.vertx.keypair.device.client.impl;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import cn.geekcity.xiot.crypto.ed25519.Ed25519Util;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.common.authentication.XcpAuthenticationType;
import cn.geekcity.xiot.xcp.vertx.keypair.common.XcpLTSKGetter;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClientCipher;

/**
 * @author ouyang
 */
public class XcpDeviceClientCipherImpl implements XcpDeviceClientCipher {

    private final XcpAuthenticationType authentication;
    private String did;
    private DeviceType type;
    private final XcpLTSKGetter getter;
    private final byte[] serverLtpk;

    public XcpDeviceClientCipherImpl(String did, XcpLTSKGetter getter, byte[] serverLtpk) {
        this.authentication = XcpAuthenticationType.DEVICE_ID;
        this.did = did;
        this.getter = getter;
        this.serverLtpk = serverLtpk;
    }

    public XcpDeviceClientCipherImpl(DeviceType type, XcpLTSKGetter getter, byte[] serverLtpk) {
        this.authentication = XcpAuthenticationType.DEVICE_TYPE;
        this.type = type;
        this.getter = getter;
        this.serverLtpk = serverLtpk;
    }

    @Override
    public XcpAuthenticationType authenticationType() {
        return authentication;
    }

    @Override
    public byte[] sign(byte[] info) throws IotError {
        Ed25519Keypair keyPair;

        switch (authentication) {
            case DEVICE_ID:
                keyPair = getter.getKeypair(did);
                break;

            case DEVICE_TYPE:
                keyPair = getter.getKeypair(type);
                break;

            default:
                throw new IotError(Status.AUTHENTICATION_NOT_SUPPORTED, "authentication type not supported: " + authentication);
        }

        return sign(keyPair, info);
    }

    private byte[] sign(Ed25519Keypair keyPair, byte[] info) {
        return Ed25519Util.sign(keyPair.getPrivateKey(), info);
    }

    @Override
    public boolean verify(byte[] info, byte[] signature) {
        return Ed25519Util.verify(serverLtpk, info, signature);
    }
}