package cn.geekcity.xiot.xcp.vertx.keypair.device.client;

import cn.geekcity.xiot.xcp.vertx.keypair.device.client.impl.XcpDeviceClientCipherImpl;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.xcp.common.authentication.XcpAuthenticationType;
import cn.geekcity.xiot.xcp.vertx.keypair.common.XcpLTSKGetter;

public interface XcpDeviceClientCipher {

    static XcpDeviceClientCipher create(String did, XcpLTSKGetter getter, byte[] serverLtpk) {
        return new XcpDeviceClientCipherImpl(did, getter, serverLtpk);
    }

    static XcpDeviceClientCipher create(DeviceType type, XcpLTSKGetter getter, byte[] serverLtpk) {
        return new XcpDeviceClientCipherImpl(type, getter, serverLtpk);
    }

    XcpAuthenticationType authenticationType();

    byte[] sign(byte[] info) throws IotError;

    boolean verify(byte[] info, byte[] signature);
}