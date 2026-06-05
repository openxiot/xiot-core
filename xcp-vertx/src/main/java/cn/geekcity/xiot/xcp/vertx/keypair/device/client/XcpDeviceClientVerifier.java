package cn.geekcity.xiot.xcp.vertx.keypair.device.client;

import cn.geekcity.xiot.xcp.vertx.keypair.device.client.impl.XcpDeviceClientVerifierImpl;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.XcpSessionKey;

import io.vertx.core.Future;
import io.vertx.core.impl.logging.Logger;

public interface XcpDeviceClientVerifier {

    static XcpDeviceClientVerifier create(
            Logger logger,
            XcpDeviceClient client,
            String version,
            XcpDeviceClientCipher cipher,
            XcpFrameCodecType frameCodecType
    ) {
        return new XcpDeviceClientVerifierImpl(logger, client, version, cipher, frameCodecType);
    }

    Future<XcpSessionKey> start();
}