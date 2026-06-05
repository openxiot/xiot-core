package cn.geekcity.xiot.xcp.netty.device.server;

import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncBiHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;

import java.net.SocketAddress;
import java.util.List;

/**
 * @author ouyang
 */
public interface XcpEndpoint {

    /**
     * handle websocket frame
     * @param frame the websocket frame
     */
    void onRecv(WebSocketFrame frame);

    /**
     * Close the endpoint, so the connection with remote XCP client
     */
    void close();

    /**
     * get next message id
     * @return the query identifier to be send
     */
    String nextId();

    /**
     * get device id
     * @return the device identifier as provided by the remote XCP client
     */
    String deviceId();

    /**
     * get device
     * @return the device instance as provided by the remote XCP client
     */
    DeviceImage device();

    /**
     * get remote address
     * @return the remote address for this socket
     */
    SocketAddress remoteAddress();

    /**
     * get local address
     * @return the local address for this socket
     */
    SocketAddress localAddress();

    /**
     * connected
     * @return  if the connection between remote client and local endpoint is established/open
     */
    boolean connected();

    /**
     * Set a disconnect handler on the XCP endpoint. This handler is called when a DISCONNECT
     * message is received by the remote XCP client
     *
     * @param handler the handler
     * @return a reference to this, so the API can be used fluently
     */
    XcpEndpoint disconnectHandler(XcpCompletedHandler<Void> handler);

    /**
     * Set an exception handler. This will be called when an error at protocol level happens
     *
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint exceptionHandler(XcpAsyncHandler<Throwable> handler);

    /**
     * Active handler, This will be called when endpoint active
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint activeHandler(XcpAsyncHandler<XcpEndpoint> handler);

    /**
     * Inactive handler, This will be called when endpoint inactive
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint inactiveHandler(XcpAsyncHandler<XcpEndpoint> handler);

    /**
     * Online handler, This will be called when device online
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint onlineHandler(XcpAsyncHandler<DeviceImage> handler);

    /**
     * Offline handler,  This will be called when device offline
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint offlineHandler(XcpAsyncHandler<DeviceImage> handler);

    /**
     * Children handler,  This will be called when children added
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint childrenAddedHandler(XcpAsyncBiHandler<DeviceImage, List<DeviceImage>> handler);

    /**
     * Children handler,  This will be called when children removed
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint childrenRemovedHandler(XcpAsyncBiHandler<DeviceImage, List<DeviceImage>> handler);

    /**
     * Property handler, This will be called when an properties changed
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint propertiesHandler(XcpAsyncBiHandler<DeviceImage, List<PropertyOperation>> handler);

    /**
     * Event handler, This will be called when an event occurred
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint eventHandler(XcpAsyncBiHandler<DeviceImage, EventOperation> handler);

    /**
     * Set an query handler. This will be called when an query received
     *
     * @param method the method of query
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint addQueryHandler(String method, XcpAsyncHandler<IQQuery> handler);

    /**
     * Send a query. This will be called when an result received
     *
     * @param query the query
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint sendQuery(IQQuery query, XcpCompletedHandler<IQResult> handler);

    /**
     * send a result for query
     *
     * @param result the result for query
     * @return a reference to this, so the API can be used fluently
     */
    XcpEndpoint sendResult(IQResult result);

    /**
     * Set a error for query
     *
     * @param error the error for query
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint sendError(IQError error);

    /**
     * execute the query that will be called when the endpoint is actually invoked (or has failed).
     *
     * @param query the query invocation
     * @param handler the handler called on completion
     * @return  a reference to this, so the API can be used fluently
     */
    XcpEndpoint execute(IQQuery query, XcpCompletedHandler<IQResult> handler);
}