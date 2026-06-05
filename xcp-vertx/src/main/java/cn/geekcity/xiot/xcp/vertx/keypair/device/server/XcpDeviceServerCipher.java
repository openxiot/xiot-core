package cn.geekcity.xiot.xcp.vertx.keypair.device.server;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.xcp.vertx.keypair.common.XcpLTPKGetter;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl.XcpDeviceServerCipherImpl;
import io.vertx.core.Future;

public interface XcpDeviceServerCipher {

    static XcpDeviceServerCipher create(byte[] seed, XcpLTPKGetter getter) {
        return new XcpDeviceServerCipherImpl(seed, getter);
    }

    byte[] sign(byte[] info);

    Future<Void> verify(String deviceId, byte[] info, byte[] signature);

    Future<Void> verify(Urn deviceType, byte[] info, byte[] signature, String did);
}