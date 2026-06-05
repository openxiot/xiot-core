package cn.geekcity.xiot.xcp.vertx.common.device.server;

import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import io.vertx.codegen.annotations.CacheReturn;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.net.SocketAddress;

import java.util.List;

/**
 * @author ouyang
 */
public interface XcpDeviceEndpoint {

    /**
     * Close the endpoint, so the connection with remote XCP client
     */
    void close();

    /**
     * get endpoint id
     * @return the endpoint identifier as provided by the remote XCP client
     */
    @CacheReturn
    String id();

    /**
     * get next message id
     * @return the query identifier to be sent
     */
    String nextStanzaId();

    /**
     * get device id
     * @return the device identifier as provided by the remote XCP client
     */
    @CacheReturn
    String deviceId();

    /**
     * get device
     * @return the device instance as provided by the remote XCP client
     */
    @CacheReturn
    DeviceImage root();

    /**
     * get remote address
     * @return the remote address for this socket
     */
    @CacheReturn
    SocketAddress remoteAddress();

    /**
     * get local address
     * @return the local address for this socket
     */
    @CacheReturn
    SocketAddress localAddress();

    /**
     * connected
     * @return  if the connection between remote client and local endpoint is established/open
     */
    boolean connected();

    /**
     * protocol
     * @return access protocol
     */
    String protocol();

    /**
     * Set a disconnect handler on the XCP endpoint. This handler is called when a DISCONNECT
     * message is received by the remote XCP client
     *
     * @param handler the handler
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceEndpoint disconnectHandler(Handler<Void> handler);

    /**
     * Set an exception handler. This will be called when an error at protocol level happens
     *
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceEndpoint exceptionHandler(Handler<Throwable> handler);

    /**
     * Set a query handler. This will be called when a query received
     *
     * @param method the method of query
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceEndpoint addQueryHandler(String method, Handler<IQQuery> handler);

    /**
     * Set a message handler. This will be called when a message received
     *
     * @param topic the topic of message
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceEndpoint addMessageHandler(String topic, Handler<Message<? extends Notice>> handler);

    /**
     * Send a query. This will be called when a result received
     *
     * @param query the query
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceEndpoint send(IQQuery query, Handler<AsyncResult<IQ>> handler);

    /**
     * Send a query. This will be called when a result received
     *
     * @param query the query
     * @param handler the handler
     * @param timeout timeout(second)
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceEndpoint send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeout);

    /**
     * send a result for query
     *
     * @param result the result for query
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceEndpoint send(IQResult result);

    /**
     * Set a error for query
     *
     * @param error the error for query
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceEndpoint send(IQError error);

    /**
     * send a message to device endpoint
     *
     * @param message the message to be sent
     * @return XcpDeviceEndpoint
     */
    @Fluent
    XcpDeviceEndpoint send(Message<? extends Notice> message);

    /**
     * get properties
     * @param stanzaId stanzaId
     * @param properties the properties to be got
     * @return  a result for execute
     */
    Future<List<PropertyOperation>> getProperties(String stanzaId, List<PropertyOperation> properties);

    /**
     * get properties
     * @param stanzaId stanzaId
     * @param properties the properties to be set
     * @return  a result for execute
     */
    Future<List<PropertyOperation>> setProperties(String stanzaId, List<PropertyOperation> properties);

    /**
     * invoke actions
     * @param stanzaId stanzaId
     * @param actions the actions to be invocation
     * @return  a result for execute
     */
    Future<List<ActionOperation>> invokeActions(String stanzaId, List<ActionOperation> actions);

    /**
     * get property
     * @param stanzaId stanzaId
     * @param property the property to be got
     * @return  a result for execute
     */
    Future<PropertyOperation> getProperty(String stanzaId, PropertyOperation property);

    /**
     * get property
     * @param stanzaId stanzaId
     * @param property the property to be set
     * @return  a result for execute
     */
    Future<PropertyOperation> setProperty(String stanzaId, PropertyOperation property);

    /**
     * invoke action
     * @param stanzaId stanzaId
     * @param action the action to be invocation
     * @return  a result for execute
     */
    Future<ActionOperation> invokeAction(String stanzaId, ActionOperation action);

    /**
     * 发送数据
     * @param stanza 待发送的stanza对象
     */
    void write(Stanza stanza);
}