package cn.geekcity.xiot.xcp.vertx.keypair.device.server;

/**
 * @author ouyang
 */
public interface XcpControllerEndpointHandler {

    void onActive(XcpControllerEndpoint endpoint);

    void onInactive(XcpControllerEndpoint endpoint);
}
