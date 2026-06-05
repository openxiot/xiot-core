package cn.geekcity.xiot.xcp.netty.controller.impl;

import cn.geekcity.xiot.xcp.stanza.Stanza;

/**
 * XcpControllerHandler
 */
public interface XcpControllerHandler {

    /**
     * handle connected
     */
    void onConnected();

    /**
     * handle disconnected
     */
    void onDisconnected();

    /**
     * handle stanza
     * @param stanza stanza
     */
    void onStanza(Stanza stanza);

    /**
     * handle idle
     */
    void onIdle();
}