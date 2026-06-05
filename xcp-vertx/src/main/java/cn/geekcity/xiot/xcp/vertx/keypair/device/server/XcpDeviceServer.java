package cn.geekcity.xiot.xcp.vertx.keypair.device.server;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.common.device.server.*;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl.ws.XcpDeviceServerWsImpl;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServerOptions;

import java.util.Collection;

public interface XcpDeviceServer {

    /**
     * Return a XCP server instance
     *
     * @param vertx Vert.x instance
     * @param options Http server options
     * @param cipher XCP server cipher
     * @param accessKey XCP Device AccessKey
     * @param ownership XCP Ownership
     * @param factory the device instance factory
     * @return XCP server instance
     */
    static XcpDeviceServer createWs(
            Vertx vertx,
            HttpServerOptions options,
            XcpDeviceServerCipher cipher,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            XcpDeviceFactory factory
    ) {
        return createWs(vertx, options, cipher, accessKey, ownership, factory, XcpControllerType.NONE);
    }

    /**
     * Return a XCP server instance using default options
     *
     * @param vertx Vert.x instance
     * @param cipher XCP server cipher
     * @param accessKey XCP Device AccessKey
     * @param ownership XCP Ownership
     * @param factory the device instance factory
     * @param controllerType the controller type
     * @return XCP server instance
     */
    static XcpDeviceServer createWs(
            Vertx vertx,
            XcpDeviceServerCipher cipher,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            XcpDeviceFactory factory,
            XcpControllerType controllerType
    ) {
        return createWs(vertx, new HttpServerOptions(), cipher, accessKey, ownership, factory, controllerType);
    }

    /**
     * Return a XCP server instance
     *
     * @param vertx Vert.x instance
     * @param options Http server options
     * @param cipher XCP server cipher
     * @param accessKey XCP Device AccessKey
     * @param ownership XCP Ownership
     * @param factory the device instance factory
     * @param controllerType the controller type
     * @return XCP server instance
     */
    static XcpDeviceServer createWs(
            Vertx vertx,
            HttpServerOptions options,
            XcpDeviceServerCipher cipher,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            XcpDeviceFactory factory,
            XcpControllerType controllerType
    ) {
        return new XcpDeviceServerWsImpl(vertx, options, cipher, accessKey, ownership, factory, controllerType);
    }

    /**
     * Start the server listening for incoming connections using the specified options
     * through the constructor
     *
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceServer listen();

    /**
     * Start the server listening for incoming connections on the port specified but on
     * "0.0.0.0" as host. It ignores any options specified through the constructor
     *
     * @param port the port to listen on
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceServer listen(int port);

    /**
     * Start the server listening for incoming connections on the port and host specified
     *
     * @param port the port to listen on
     * @param host the host to listen on
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceServer listen(int port, String host);

    /**
     * Start the server listening for incoming connections using the specified options
     * through the constructor
     *
     * @param listenHandler handler called when the asynchronous listen call ends
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceServer listen(Handler<AsyncResult<XcpDeviceServer>> listenHandler);

    /**
     * Start the server listening for incoming connections on the port specified but on
     * "0.0.0.0" as host. It ignores any options specified through the constructor
     *
     * @param port          the port to listen on
     * @param listenHandler handler called when the asynchronous listen call ends
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceServer listen(int port, Handler<AsyncResult<XcpDeviceServer>> listenHandler);

    /**
     * Start the server listening for incoming connections on the port and host specified
     * It ignores any options specified through the constructor
     *
     * @param port          the port to listen on
     * @param host          the host to listen on
     * @param listenHandler handler called when the asynchronous listen call ends
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpDeviceServer listen(int port, String host, Handler<AsyncResult<XcpDeviceServer>> listenHandler);

    /**
     * The actual port the server is listening on. This is useful if you bound the server specifying 0 as port number
     * signifying an ephemeral port
     *
     * @return the actual port the server is listening on.
     */
    int actualPort();

    /**
     * Close the server.
     * <p>
     * The close happens asynchronously and the server may not be closed until some time after the call has returned.
     *
     * @return a reference to this, so the API can be used fluently
     */
    Future<Void> close();

    /**
     * Set endpoint handler for device
     *
     * @param handler the handler called on a device endpoint connected
     * @return a reference to this, so the API can be used fluently
     */
    XcpDeviceServer deviceEndpointHandler(XcpDeviceEndpointHandler handler);

    /**
     * Set endpoint handler for controller
     *
     * @param handler the handler called on a controller endpoint connected
     * @return a reference to this, so the API can be used fluently
     */
    XcpDeviceServer controllerEndpointHandler(XcpControllerEndpointHandler handler);

    /**
     * Close the server supplying a handler that will be called when the server is actually closed (or has failed).
     *
     * @param completionHandler the handler called on completion
     */
    void close(Handler<AsyncResult<Void>> completionHandler);

    /**
     * send the query that will be called when the server is actually invoked (or has failed).
     *
     * @param query the query invocation
     * @return the result for query
     */
    Future<IQ> execute(IQQuery query);

    /**
     * send a message to device
     *
     * @param did the device id
     * @param message the message
     */
    void send(String did, Message<? extends Notice> message);

    /**
     * get Device Endpoints
     *
     * @return all endpoints
     */
    Collection<XcpDeviceEndpoint> deviceEndpoints();

    /**
     * get Controller Endpoints
     *
     * @return all endpoints
     */
    Collection<XcpControllerEndpoint> controllerEndpoints();
}