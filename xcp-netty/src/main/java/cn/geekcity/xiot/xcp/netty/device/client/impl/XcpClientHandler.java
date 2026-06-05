package cn.geekcity.xiot.xcp.netty.device.client.impl;

import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import cn.geekcity.xiot.xcp.stanza.Stanza;

/**
 * @author ouyang
 */
public interface XcpClientHandler {

    /**
     * on connected
     */
    void onConnected();

    /**
     * on disconnected
     */
    void onDisconnected();

    /**
     * handle stanza
     * @param stanza stanza
     */
    void handleStanza(Stanza stanza);

    /**
     * handle data finished
     */
    void handleDataFinished();

    /**
     * get binary codec
     * @return codec
     */
    XcpBinaryCodec codec();

    /**
     * set binary codec
     * @param codec codec
     */
    void codec(XcpBinaryCodec codec);
}