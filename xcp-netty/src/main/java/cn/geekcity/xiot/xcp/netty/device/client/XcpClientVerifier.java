package cn.geekcity.xiot.xcp.netty.device.client;

import cn.geekcity.xiot.xcp.common.authentication.XcpSessionKey;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;

/**
 * XcpClientVerifier
 */
public interface XcpClientVerifier {

//    static XcpClientVerifier create(XcpClient client, String version, XcpClientCipher cipher) {
//        return new XcpClientVerifierImpl(client, version, cipher);
//    }

    /**
     * start
     * @param handler handler
     */
    void start(XcpCompletedHandler<XcpSessionKey> handler);
}